package com.designpatterns.fromzero.structural.p11_facade;

import com.designpatterns.fromzero.structural.p11_facade.after.InventoryService;
import com.designpatterns.fromzero.structural.p11_facade.after.OrderFacade;
import com.designpatterns.fromzero.structural.p11_facade.after.OrderReceipt;
import com.designpatterns.fromzero.structural.p11_facade.after.PaymentService;
import com.designpatterns.fromzero.structural.p11_facade.after.PointsService;
import com.designpatterns.fromzero.structural.p11_facade.after.ShippingService;
import com.designpatterns.fromzero.structural.p11_facade.before.ManualOrderCaller;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【故事剧场 · 门面模式】回家自己一个个乱按 4 个家电开关 vs 墙上装一个“一键回家按钮”！
 * 下面 3 场戏演给你看：手动操作有多容易按错顺序或漏步出车祸，一键门面按钮有多丝滑又会贴心善后！
 */
class FacadePatternTest {

    /**
     * 【第 1 场戏 · 事故现场】没装一键按钮，人工去挨个调 4 台电器，连出两起线上翻车事故！
     */
    @Test
    void before_manualCallerCanMisorderOrMissSubsystemSteps() {
        // 摆好 4 台各自独立的旧电器（库存、支付、物流、积分），外加一盘动作录像带
        List<String> trace = new ArrayList<>();
        var inventory = new com.designpatterns.fromzero.structural.p11_facade.before.InventoryService(
                Map.of("SKU-1", 10, "SKU-2", 10), trace
        );
        var payment = new com.designpatterns.fromzero.structural.p11_facade.before.PaymentService(trace);
        var shipping = new com.designpatterns.fromzero.structural.p11_facade.before.ShippingService(payment, trace);
        var points = new com.designpatterns.fromzero.structural.p11_facade.before.PointsService(trace);
        // 请出手动按开关的倒霉操作员
        ManualOrderCaller caller = new ManualOrderCaller();

        // === 车祸 1（记错顺序）：刚锁了 2 件货，还没刷卡付钱就手快先按了“物流发货”！ ===
        IllegalStateException misorderEx = assertThrows(
                IllegalStateException.class,
                () -> caller.placeOrderMisordered(
                        inventory, payment, shipping, points,
                        "ORD-1", "U-1", "SKU-1", 2, 199.0, "北京市海淀区"
                )
        );
        // 考官核对报错：物流机当场抓包喊“尚未支付”！
        assertTrue(misorderEx.getMessage().contains("尚未支付"));
        // 更惨的烂摊子：货架原本有 10 件，现在只剩 8 件——那 2 件货被白白锁死没人解锁了！
        assertEquals(8, inventory.getAvailableStock("SKU-1"));

        // === 车祸 2（漏按步骤）：换个入口直接忘了先调 lockStock，还把积分机给漏掉了！ ===
        IllegalStateException missingLockEx = assertThrows(
                IllegalStateException.class,
                () -> caller.placeOrderMissingPointsAndLock(
                        inventory, payment, shipping,
                        "ORD-2", "SKU-2", 2, 199.0, "北京市海淀区"
                )
        );
        // 考官核对报错：库存机因为没先锁货，直接报“未先锁定库存”炸裂！
        assertTrue(missingLockEx.getMessage().contains("未先锁定库存"));
        // 顺便看一眼用户积分罐：果然还是 0 分，漏发了！
        assertEquals(0, points.getPoints("U-1"));
    }

    /**
     * 【第 2 场戏 · 一键按钮爽飞了】装上 OrderFacade，按一下 placeOrder 自动按顺序办完 5 步！
     */
    @Test
    void after_orderFacadeOrchestratesAllFourSubsystemsInExactOrder() {
        // 把 4 台电器接入“一键下单大按钮” OrderFacade 后面
        List<String> trace = new ArrayList<>();
        InventoryService inventory = new InventoryService(Map.of("SKU-1", 10), trace);
        PaymentService payment = new PaymentService(trace);
        ShippingService shipping = new ShippingService(payment, trace);
        PointsService points = new PointsService(trace);
        OrderFacade facade = new OrderFacade(inventory, payment, shipping, points);

        // 调用方完全不用背步骤，轻轻按一下 placeOrder，直接领走一张整齐的购物小票！
        OrderReceipt receipt = facade.placeOrder("ORD-100", "U-100", "SKU-1", 2, 299.5, "上海市徐汇区");

        // === 逐项核对购物小票：订单号、支付流水、快递单号、实得积分（299.5 抹零得 299） ===
        assertEquals("ORD-100", receipt.orderId());
        assertEquals("TXN-ORD-100", receipt.transactionId());
        assertEquals("SHIP-ORD-100", receipt.trackingNo());
        assertEquals(299, receipt.grantedPoints());
        // 再去查仓库和积分罐真账：货架 10 - 2 = 8 件，会员积分稳稳涨到 299 分！
        assertEquals(8, inventory.getAvailableStock("SKU-1"));
        assertEquals(299, points.getPoints("U-100"));

        // === 倒放动作录像带逐帧验收：5 步顺序分毫不差（锁货 -> 付款 -> 扣货 -> 建物流 -> 发积分） ===
        assertEquals(List.of(
                "INVENTORY_LOCK:SKU-1x2",
                "PAYMENT_PAID:ORD-100",
                "INVENTORY_DEDUCT:SKU-1x2",
                "SHIPPING_CREATED:ORD-100",
                "POINTS_GRANTED:U-100+299"
        ), trace);
    }

    /**
     * 【第 3 场戏 · 出事自动善后】中途付钱失败时，一键按钮会不会贴心把锁住的库存退回货架？
     */
    @Test
    void after_orderFacadeUnlocksInventoryWhenPaymentFails() {
        // 摆好场景：1 号商品货架初始有 5 件货，接好一键下单按钮
        List<String> trace = new ArrayList<>();
        InventoryService inventory = new InventoryService(Map.of("SKU-1", 5), trace);
        PaymentService payment = new PaymentService(trace);
        ShippingService shipping = new ShippingService(payment, trace);
        PointsService points = new PointsService(trace);
        OrderFacade facade = new OrderFacade(inventory, payment, shipping, points);

        // 故意填一个非法负数金额 -10.0 触发收银机拒收报错
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.placeOrder("ORD-BAD", "U-100", "SKU-1", 2, -10.0, "广州市天河区")
        );

        // 考官验收善后 1：货架可用库存稳稳恢复成 5 件，刚刚锁住的 2 件已经自动放回来了！
        assertEquals(5, inventory.getAvailableStock("SKU-1"));
        // 考官验收善后 2：既然没付钱，积分自然是 0，绝不会白送！
        assertEquals(0, points.getPoints("U-100"));
        // 考官验收善后 3：录像带里清清楚楚留下了 INVENTORY_UNLOCK 解锁补偿痕迹！
        assertTrue(trace.contains("INVENTORY_UNLOCK:SKU-1x2"));
    }
}
