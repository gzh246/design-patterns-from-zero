package com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference;

/**
 * 【第 2 关参考答案 · 系好安全带的打折券】
 * 打折券的折扣率 rate 必须在 (0, 1] 之间（比如 0.8 是八折，1.0 是原价不打折）：
 * 为什么拦住 rate > 1.0？因为 1.5 倍不是优惠券，是“偷偷涨价 50%”，同样违背了优惠券的底线规矩！
 */
public class PercentDiscountCoupon implements Coupon {

    // 用 final 锁死折扣率，防止印好的八折券被人改成两折或一点五倍涨价
    private final double rate;

    public PercentDiscountCoupon(double rate) {
        // 印券拦截：折扣率 <= 0、> 1.0 或非法小数统统拒印
        if (rate <= 0 || rate > 1.0 || Double.isNaN(rate)) {
            throw new IllegalArgumentException("折扣率必须在 (0, 1] 区间内");
        }
        this.rate = rate;
    }

    @Override
    public String code() {
        // 报出本券品类代号："PERCENT"（打折券）
        return "PERCENT";
    }

    @Override
    public double applyDiscount(double orderAmount) {
        // 先检查商品原价，把负数或者算出错产生的非法小数挡在门外
        if (orderAmount < 0 || Double.isNaN(orderAmount) || Double.isInfinite(orderAmount)) {
            throw new IllegalArgumentException("订单金额不能为负数");
        }
        // 原价乘以折扣率，先乘 100 四舍五入再除 100 精确到“分”，并用 Math.max(0.0, ...) 托底确保绝不小于 0
        return Math.max(0.0, Math.round(orderAmount * rate * 100.0) / 100.0);
    }
}
