package com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference;

/**
 * 【第 2 关参考答案 · 守规矩的膨胀券】
 * 对比练手场里那个会算出 -20.0 元的闯祸版本，看看参考答案只加了两层护栏就彻底变稳了：
 * 1. 印券时检查基础面额 >= 0 且膨胀倍数 >= 1.0（既然叫“膨胀”，怎么能缩水呢？）。
 * 2. 算账时像满减券一样用 Math.max(0.0, ...) 托住 0 元底线，守住父接口 Coupon 的铁规矩！
 */
public class InflationCoupon implements Coupon {

    // 用 final 锁死基础面额和膨胀倍数，印出来的券中途不能被篡改
    private final double baseAmount;
    private final double multiplier;

    public InflationCoupon(double baseAmount, double multiplier) {
        // 印券安检：基础面额不能为负，膨胀倍数至少 1.0 倍，把算出错产生的非法小数也挡在门外
        if (baseAmount < 0 || multiplier < 1.0 || Double.isNaN(baseAmount) || Double.isNaN(multiplier)) {
            throw new IllegalArgumentException("膨胀券基础金额不能为负且倍数必须 >= 1.0");
        }
        this.baseAmount = baseAmount;
        this.multiplier = multiplier;
    }

    @Override
    public String code() {
        // 报出本券品类代号："INFLATION"（膨胀券）
        return "INFLATION";
    }

    @Override
    public double applyDiscount(double orderAmount) {
        // 算账安检：先拒掉负数或非法原价，保证输入合法
        if (orderAmount < 0 || Double.isNaN(orderAmount) || Double.isInfinite(orderAmount)) {
            throw new IllegalArgumentException("订单金额不能为负数");
        }
        // 第一步：算出膨胀后的实际抵扣额度（比如 25 元 × 2 倍 = 50 元）
        double inflated = baseAmount * multiplier;
        // 第二步（核心修复）：就算 50 元抵扣超过了 30 元原价，也必须封底成 0.0 元免费拿，
        // 绝不能返回 -20.0 打破 Coupon 父接口的“不低于 0 元”承诺！
        return Math.max(0.0, orderAmount - inflated);
    }
}
