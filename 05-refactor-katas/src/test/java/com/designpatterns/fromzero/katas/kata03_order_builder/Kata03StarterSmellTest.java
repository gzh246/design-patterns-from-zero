package com.designpatterns.fromzero.katas.kata03_order_builder;

import com.designpatterns.fromzero.katas.kata03_order_builder.starter.Order;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【第 3 关 · 案发现场取证本（坏味道复现测试）】
 * 默认 mvn test 会通过本测试——它专门留存重构前的“离谱订单证据”：
 * 顾客明明勾了“要礼物包装、不要加急”，还忘了填地址、用了比原价高三倍的折扣，
 * 老代码居然不仅放行，还把两个勾选框彻底颠倒，造出了一张应付 -20 元的幽灵订单！
 */
class Kata03StarterSmellTest {

    @Test
    void reproducesSwappedBooleansAndMissingInvariantValidationInStarter() {
        // 故事现场：我们故意用坏数据去组装一张离谱订单，看看老 Builder 会出什么洋相
        Order order = Order.builder()
                .orderId("ORD-BAD-1")
                .userId("USR-1")
                .skuId("SKU-1")
                .quantity(1)
                // 商品单价 1000 分（10 元），但优惠填了 3000 分（30 元）！
                .unitPriceCents(1000)
                .discountCents(3000)
                // 收货地址干脆留空 ""，快递员连往哪儿送都不知道！
                .shippingAddress("")
                // 顾客明确选了：要礼物包装（true），不要加急发货（false）
                .giftWrap(true)
                .priorityDelivery(false)
                .build();

        // 抓包证据 1：两个 boolean 在传给 10 参数构造器时悄悄写反了——礼物包装变成 false，加急反倒变 true！
        assertFalse(order.isGiftWrap());
        assertTrue(order.isPriorityDelivery());
        // 抓包证据 2：10 元商品减 30 元折扣，算出的应付金额居然是 -2000 分（-20 元）！
        assertEquals(-2000L, order.calculatePayableCents());
    }
}
