package com.designpatterns.fromzero.katas.kata01_payment_strategy;

import com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentReceipt;
import com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentRequest;
import com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentService;
import com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【第 1 关 · 你的通关考卷（验收 starter/，运行 mvn test -Pverify-starter 批改）】
 * 还没重构时这张卷子故意有两道大题报红；等你把 starter/PaymentService 改成策略注册表后，
 * 三道题全部变绿就说明你成功通关啦！哪道题红了，就看它上面的小故事找原因。
 */
class Kata01StarterAcceptanceTest {

    @Test
    void existingChannelsComputeExpectedFees() {
        // 考题 1（老顾客不能受影响）：检查支付宝、微信、银联这三家老渠道的算钱规矩有没有被你改坏。
        // 如果这里报红：检查各渠道费率（支付宝/微信 0.6% 且 VIP 免费，银联 0.3%）、四舍五入或大小写处理。
        PaymentService service = new PaymentService();

        // 剧本 A：普通顾客支付宝花 1000 元 -> 小票写 "ALIPAY"、手续费 6.0 元、状态 "PAID"
        PaymentReceipt alipayNonVip = service.checkout(new PaymentRequest("ALIPAY", "ORD-101", 1000.0, false));
        assertEquals("ALIPAY", alipayNonVip.channel());
        assertEquals(6.0, alipayNonVip.fee(), 0.001);
        assertEquals("PAID", alipayNonVip.status());

        // 剧本 B：VIP 顾客偷懒敲了小写 "alipay" -> 既要大小写通吃，又要给 VIP 免手续费（0.0 元）
        PaymentReceipt alipayVip = service.checkout(new PaymentRequest("alipay", "ORD-102", 1000.0, true));
        assertEquals(0.0, alipayVip.fee(), 0.001);

        // 剧本 C：普通顾客微信花 500 元 -> 按 0.6% 算刚好收 3.0 元手续费
        PaymentReceipt wechat = service.checkout(new PaymentRequest("WECHAT", "ORD-103", 500.0, false));
        assertEquals(3.0, wechat.fee(), 0.001);

        // 剧本 D：普通顾客银联花 1000 元 -> 按 0.3% 算刚好收 3.0 元手续费
        PaymentReceipt unionPay = service.checkout(new PaymentRequest("UNIONPAY", "ORD-104", 1000.0, false));
        assertEquals(3.0, unionPay.fee(), 0.001);
    }

    @Test
    void invalidInputsAreRejectedAcrossAllChannels() {
        // 考题 2（门口保安抓坏蛋）：模拟 5 种奇葩捣乱订单，统统必须扔出 IllegalArgumentException 拒之门外！
        // 如果这里报红：说明你还没把金额 <= 0 和空渠道校验收到 checkout 入口统一把关哦。
        PaymentService service = new PaymentService();

        // 捣乱 1：顾客两手空空，连付款纸条都没递（传了 null）
        assertThrows(IllegalArgumentException.class, () -> service.checkout(null));
        // 捣乱 2：订单号只填了一个空格 " "，想蒙混过关
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(new PaymentRequest("ALIPAY", " ", 100.0, false)));
        // 捣乱 3：支付宝想付 0 元买霸王餐
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(new PaymentRequest("ALIPAY", "ORD-105", 0.0, false)));
        // 捣乱 4（重点抓捕）：假装黑客传了个 -50 元银联订单来白嫖，必须当场拦下！
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(new PaymentRequest("UNIONPAY", "ORD-106", -50.0, false)));
        // 捣乱 5：没选任何支付渠道（空字符串 ""），不能混成“未接入渠道”，要明确提示参数不对
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(new PaymentRequest("", "ORD-107", 50.0, false)));
    }

    @Test
    void supportsDynamicChannelRegistrationWithoutModifyingService() {
        // 考题 3（插上新插头就能用）：不改 PaymentService 一行代码，
        // 现场注册一个新渠道“数字人民币 DIGITAL_RMB”，支持名单立刻可见，小写也能顺利买单！
        // 如果这里报红：检查 registerStrategy 有没有真存进 Map、supportedChannels 是不是还写死着。
        PaymentService service = new PaymentService();

        // 现场制作并插上一个“数字人民币”策略插头（免手续费）
        service.registerStrategy(new PaymentStrategy() {
            @Override
            public String channelCode() {
                // 告诉总台这个新插头的大名
                return "DIGITAL_RMB";
            }

            @Override
            public PaymentReceipt pay(PaymentRequest request) {
                // 模拟数字人民币：0 手续费，直接开出“已付款”小票
                return new PaymentReceipt(request.orderId(), "DIGITAL_RMB", request.amount(), 0.0, "PAID");
            }
        });

        // 验收 1：对外公示的支持名单里，必须能马上看到 "DIGITAL_RMB"（证明名单不是写死的！）
        assertTrue(service.supportedChannels().contains("DIGITAL_RMB"));
        // 验收 2：顾客用小写 "digital_rmb" 买 299 元商品，核对渠道名、实付、0 手续费、状态全部达标！
        PaymentReceipt receipt = service.checkout(new PaymentRequest("digital_rmb", "ORD-201", 299.0, false));
        assertEquals("DIGITAL_RMB", receipt.channel());
        assertEquals(299.0, receipt.paidAmount(), 0.001);
        assertEquals(0.0, receipt.fee(), 0.001);
        assertEquals("PAID", receipt.status());
    }
}
