package com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter;

/**
 * 【第 2 关练手场 · 没系安全带的“打折券”】
 * 你好呀！我是“打几折”的百分比优惠券，比如 rate = 0.8 就代表打八折（50 元商品只收 40 元）。
 * 不过我现在缺少门票检查：如果有人手滑给我填了 rate = 1.5，我就变成“反向涨价 50% 坑人券”啦！
 */
public class PercentDiscountCoupon implements Coupon {

    // 折扣比例（正常应该是大于 0、小于等于 1.0 的小数，比如 0.8 表示打八折）
    private final double rate;

    public PercentDiscountCoupon(double rate) {
        // TODO [给你的小线索]: 仔细想想合法的折扣率应该在什么范围？
        // 如果 rate <= 0（负数或免费乱折）、rate > 1.0（居然比原价还贵，破坏了优惠券的底线规矩！）或是非法小数，构造时就该扔出 IllegalArgumentException 拦住！
        this.rate = rate;
    }

    @Override
    public String code() {
        // 报出我的身份代号："PERCENT"（百分比折扣券）
        return "PERCENT";
    }

    @Override
    public double applyDiscount(double orderAmount) {
        // TODO [给你的小线索]: 记得检查负数/非法 orderAmount，顺便思考一下保留两位小数四舍五入和 0 元封底哦！
        return orderAmount * rate;
    }
}
