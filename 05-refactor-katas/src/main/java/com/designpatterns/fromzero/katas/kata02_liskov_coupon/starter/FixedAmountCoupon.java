package com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter;

/**
 * 【第 2 关练手场 · 乖巧的满减券（代金券）】
 * 你好呀！我是最常见的“立减 X 元”优惠券，比如买 30 元减 10 元。
 * 我已经懂得用 Math.max(0.0, ...) 守住“最低 0 元免单、绝不算出负数”的规矩——你可以拿我当好榜样去对照 InflationCoupon 哦！
 */
public class FixedAmountCoupon implements Coupon {

    // 这张券固定能抵扣多少钱；加上 final 就像把面额印在纸上后塑封，以后谁也不能改
    private final double discountAmount;

    public FixedAmountCoupon(double discountAmount) {
        // TODO [给你的小线索]: 虽然我算账时很乖，但万一印券的时候有人传了负数面额（比如 -10 元）或者非法浮点值，要不要在门口就拒绝印出来？
        this.discountAmount = discountAmount;
    }

    @Override
    public String code() {
        // 报出我的身份代号："FIXED"（固定金额减免券）
        return "FIXED";
    }

    @Override
    public double applyDiscount(double orderAmount) {
        // TODO [给你的小线索]: 如果有人拿着一张负数的商品原价单来问我折后多少钱，要不要顺手也把负 orderAmount 拦住？
        // 好榜样示范：原价减去面额后如果低于 0，就用 Math.max(0.0, ...) 托住底，最低只算 0 元！
        return Math.max(0.0, orderAmount - discountAmount);
    }
}
