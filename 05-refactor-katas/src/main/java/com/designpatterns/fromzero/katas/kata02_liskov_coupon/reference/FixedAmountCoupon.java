package com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference;

/**
 * 【第 2 关参考答案 · 满减券（立减固定金额）】
 * 比如“立减 10 元券”。为什么不仅在算账时托底，连构造方法里也加了门检？
 * 因为我们要把错误消灭在“印券那一刻”，绝不允许系统里诞生一张“减 -10 元”的怪胎优惠券！
 */
public class FixedAmountCoupon implements Coupon {

    // 加上 final 锁死面额：优惠券印好之后，面值终身不能被别人偷偷调大或调小
    private final double discountAmount;

    public FixedAmountCoupon(double discountAmount) {
        // 印券时把关：把负数或者算出错产生的非法小数挡在门外
        if (discountAmount < 0 || Double.isNaN(discountAmount) || Double.isInfinite(discountAmount)) {
            throw new IllegalArgumentException("满减金额不能为负数");
        }
        this.discountAmount = discountAmount;
    }

    @Override
    public String code() {
        // 报出本券品类代号："FIXED"（固定满减券）
        return "FIXED";
    }

    @Override
    public double applyDiscount(double orderAmount) {
        // 算账前把关：把负数或者算出错产生的非法小数挡在门外
        if (orderAmount < 0 || Double.isNaN(orderAmount) || Double.isInfinite(orderAmount)) {
            throw new IllegalArgumentException("订单金额不能为负数");
        }
        // 守住 0 元底线：原价减去面额后，用 Math.max(0.0, ...) 托底（最多免费送，绝不返回负数倒贴钱！）
        return Math.max(0.0, orderAmount - discountAmount);
    }
}
