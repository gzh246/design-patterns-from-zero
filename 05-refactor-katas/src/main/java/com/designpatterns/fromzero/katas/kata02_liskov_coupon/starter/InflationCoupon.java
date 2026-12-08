package com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter;

/**
 * 【第 2 关练手场 · 捅了大篓子的“膨胀券”】
 * 你好呀！我是大促活动新出的“魔法膨胀券”：本来面额 25 元，翻 2 倍膨胀成 50 元抵扣！
 * 可我闯大祸了：顾客买个 30 元的玩具用我结账，我直接算 30 - 50 = -20 元！
 * 结果收银员拿着 -20 元去扣钱包，钱包反倒白白多出 20 块钱！我严重破坏了优惠券家族“折后不能小于 0”的规矩……快来救救我！
 */
public class InflationCoupon implements Coupon {

    // 基础面额（比如 25 元）和膨胀倍数（比如 2.0 倍）
    private final double baseAmount;
    private final double multiplier;

    public InflationCoupon(double baseAmount, double multiplier) {
        // TODO [给你的小线索]: 造券的时候检查一下：基础面额能是负数吗？叫“膨胀券”，倍数如果小于 1.0（越膨胀越小）或者传了算出错产生的非法小数，是不是该直接抛异常拒绝？
        this.baseAmount = baseAmount;
        this.multiplier = multiplier;
    }

    @Override
    public String code() {
        // 报出我的身份代号："INFLATION"（膨胀券）
        return "INFLATION";
    }

    @Override
    public double applyDiscount(double orderAmount) {
        // TODO [给你的小线索]: 罪魁祸首就在下面这两行！当膨胀后的抵扣额（50 元）比商品原价（30 元）还大时，
        // 直接相减会得到 -20.0，破坏了父接口 Coupon“折后价必须 >= 0”的约定！
        // TODO [给你的小线索]: 快去抄一下乖孩子 FixedAmountCoupon 的“0 元托底”作业，顺便也把负数的 orderAmount 挡在门外吧！
        double inflated = baseAmount * multiplier;
        return orderAmount - inflated;
    }
}
