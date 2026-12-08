package com.designpatterns.fromzero.katas.kata03_order_builder;

import com.designpatterns.fromzero.katas.kata03_order_builder.starter.Order;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【第 3 关 · 你的通关考卷（验收 starter/，运行 mvn test -Pverify-starter 批改）】
 * 这一关考你两件事：1）把 10 个字段（尤其是礼物包装和加急发货）严丝合缝地对号入座；
 * 2）在 build() 门口当好质检员，把缺编号、空地址、0 件、折扣超总价的坏单统统拒之门外！
 */
class Kata03StarterAcceptanceTest {

    @Test
    void buildsValidOrderWithExactFieldMapping() {
        // 考题 1（正常买键盘）：顾客买 2 把单价 299 元（29900 分）的机械键盘，用 50 元（5000 分）优惠券，
        // 寄往杭州，勾选“要礼物包装（true）+ 不要加急（false）”。
        // 如果这里报红：八成是 Builder.build() 里 giftWrap 和 priorityDelivery 还是传反的！
        Order order = Order.builder()
                // 填写订单身份三件套（单号、用户、商品）
                .orderId("ORD-301")
                .userId("USR-88")
                .skuId("SKU-KEYBOARD")
                // 填写数量与金额（2 件 × 29900 分 - 5000 分优惠）
                .quantity(2)
                .unitPriceCents(29900)
                .discountCents(5000)
                // 填写收货地址与优惠券码
                .shippingAddress("杭州市西湖区文三路99号")
                .couponCode("VIP50")
                // 重点测试：要礼物包装（true），不要加急发货（false）
                .giftWrap(true)
                .priorityDelivery(false)
                .build();

        // 逐项核对第 1 组：订单号、用户 ID、商品货号
        assertEquals("ORD-301", order.getOrderId());
        assertEquals("USR-88", order.getUserId());
        assertEquals("SKU-KEYBOARD", order.getSkuId());
        // 逐项核对第 2 组：件数、单价分、优惠分
        assertEquals(2, order.getQuantity());
        assertEquals(29900, order.getUnitPriceCents());
        assertEquals(5000, order.getDiscountCents());
        // 逐项核对第 3 组：收货地址、优惠券码
        assertEquals("杭州市西湖区文三路99号", order.getShippingAddress());
        assertEquals("VIP50", order.getCouponCode());
        // 重点核对曾经写反的两个开关：礼物包装必须是 true，加急发货必须是 false
        assertTrue(order.isGiftWrap());
        assertFalse(order.isPriorityDelivery());
        // 核对总价算账：2 × 29900 - 5000 = 54800 分（548.00 元）
        assertEquals(54800, order.calculatePayableCents());
    }

    @Test
    void rejectsMissingRequiredFieldsAndInvalidInvariants() {
        // 考题 2（出厂质检抓幽灵订单）：故意递上 4 张不合规的坏订单草稿，build() 必须全部抛出 IllegalArgumentException！
        // 如果这里报红：看看下面 4 种坏单里，哪一种还没在你的 Builder.build() 里加 if 拦截。

        // 坏单 1（漏填单号）：压根没设 orderId（为 null） -> 必须拦截！
        // 如果这里报红：检查 build() 里有没有校验 orderId/userId/skuId/shippingAddress 非空。
        assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .userId("USR-88")
                .skuId("SKU-1")
                .quantity(1)
                .unitPriceCents(1000)
                .shippingAddress("上海")
                .build());

        // 坏单 2（空格假地址）：收货地址只敲了三个空格 "   " 想糊弄快递员 -> 必须用 isBlank() 拦截！
        // 小提醒：不要只用 isEmpty()，因为 "   " 的长度是 3，只有 isBlank() 能抓出纯空格！
        assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .orderId("ORD-302")
                .userId("USR-88")
                .skuId("SKU-1")
                .quantity(1)
                .unitPriceCents(1000)
                .shippingAddress("   ")
                .build());

        // 坏单 3（买 0 件空气）：购买数量填了 0 件 -> 必须要求 quantity > 0！
        // 顺便检查一下你的单价 unitPriceCents > 0 和优惠 discountCents >= 0 也没漏哦。
        assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .orderId("ORD-303")
                .userId("USR-88")
                .skuId("SKU-1")
                .quantity(0)
                .unitPriceCents(1000)
                .shippingAddress("上海")
                .build());

        // 坏单 4（超额优惠白嫖）：10 元商品居然想用 20 元折扣（折扣大于总价会算出负数！） -> 必须拦截！
        // 记得先算总价 subtotal = quantity * unitPriceCents，再拦截 discountCents > subtotal！
        assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .orderId("ORD-304")
                .userId("USR-88")
                .skuId("SKU-1")
                .quantity(1)
                .unitPriceCents(1000)
                .discountCents(2000)
                .shippingAddress("上海")
                .build());
    }
}
