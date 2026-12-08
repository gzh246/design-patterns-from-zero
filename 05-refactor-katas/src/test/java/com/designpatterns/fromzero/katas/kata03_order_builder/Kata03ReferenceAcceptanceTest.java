package com.designpatterns.fromzero.katas.kata03_order_builder;

import com.designpatterns.fromzero.katas.kata03_order_builder.reference.Order;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【第 3 关 · 参考答案体检单（验收 reference/）】
 * 用来验证参考答案里的“私有构造器 + 链式命名 Builder + build() 全套体检”不仅 10 个字段零错位，
 * 还能把各种残缺、糊弄、倒贴钱的幽灵订单全部扼杀在摇篮里！
 * 读测试小技巧：价格单位全是“分”（比如 29900 分 = 299.00 元），assertTrue/assertFalse 用来检查勾选框真假！
 */
class Kata03ReferenceAcceptanceTest {

    @Test
    void buildsValidOrderWithExactFieldMapping() {
        // 故事 1（清晰点单买两把键盘）：像填网购购物清单一样，按清楚的名字一项项填好 10 个格子，最后 build() 盖章！
        Order order = Order.builder()
                // 订单号、买家 ID、商品货号
                .orderId("ORD-301")
                .userId("USR-88")
                .skuId("SKU-KEYBOARD")
                // 买 2 把键盘，每把 299 元（29900 分），用优惠减掉 50 元（5000 分）
                .quantity(2)
                .unitPriceCents(29900)
                .discountCents(5000)
                // 寄往杭州，并附带 VIP50 优惠券码
                .shippingAddress("杭州市西湖区文三路99号")
                .couponCode("VIP50")
                // 明确选择：要礼物包装（true），不要加急发货（false）
                .giftWrap(true)
                .priorityDelivery(false)
                .build();

        // 逐个验货第 1 组（身份信息）：订单号、买家 ID、商品货号丝毫不差
        assertEquals("ORD-301", order.getOrderId());
        assertEquals("USR-88", order.getUserId());
        assertEquals("SKU-KEYBOARD", order.getSkuId());
        // 逐个验货第 2 组（数量与钱数）：2 件、单价 29900 分、优惠 5000 分
        assertEquals(2, order.getQuantity());
        assertEquals(29900, order.getUnitPriceCents());
        assertEquals(5000, order.getDiscountCents());
        // 逐个验货第 3 组（地址与优惠券）：原样保存
        assertEquals("杭州市西湖区文三路99号", order.getShippingAddress());
        assertEquals("VIP50", order.getCouponCode());
        // 逐个验货第 4 组（最易传反的双开关）：礼物包装稳稳是 true，加急发货稳稳是 false！
        assertTrue(order.isGiftWrap());
        assertFalse(order.isPriorityDelivery());
        // 实付金额校验：2 × 29900 - 5000 = 54800 分（548.00 元）
        assertEquals(54800, order.calculatePayableCents());
    }

    @Test
    void rejectsMissingRequiredFieldsAndInvalidInvariants() {
        // 故事 2（质检台拦截 4 种坏单）：只要有一条规矩不合格，build() 就会立刻抛 IllegalArgumentException，
        // 保证系统里绝对不会诞生“半成品”或“负金额”的幽灵订单！

        // 坏单 1（漏填身份证）：没调用 .orderId(...)，订单号是 null -> 质检台立刻拦截！
        // 说明必填字段一旦缺席，build() 就会直接报错，绝不放行“无名订单”！
        assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .userId("USR-88")
                .skuId("SKU-1")
                .quantity(1)
                .unitPriceCents(1000)
                .shippingAddress("上海")
                .build());

        // 坏单 2（拿空格糊弄快递员）：收货地址只敲了三个空格 "   " -> 必须被 isBlank() 识破拦住！
        // 注意：只检查 address == null 或 isEmpty() 可不够，空格串必须用 isBlank() 才能抓出来！
        assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .orderId("ORD-302")
                .userId("USR-88")
                .skuId("SKU-1")
                .quantity(1)
                .unitPriceCents(1000)
                .shippingAddress("   ")
                .build());

        // 坏单 3（买 0 件空气商品）：quantity 填了 0 -> 数量必须严格大于 0，当场拦截！
        // 顺带保障：商品单价同样必须 > 0，优惠金额不能 < 0！
        assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .orderId("ORD-303")
                .userId("USR-88")
                .skuId("SKU-1")
                .quantity(0)
                .unitPriceCents(1000)
                .shippingAddress("上海")
                .build());

        // 坏单 4（跨字段超额白嫖）：商品总价只有 1000 分，优惠却填了 2000 分 -> 严防算出负数应付，当场拦截！
        // 这就是把校验集中在 build() 的威力：所有字段凑齐后才能把“折扣 <= 数量 × 单价”的账算清楚！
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
