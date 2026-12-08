package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before;

/**
 * 【反面教材】子类偷偷改坏了父类的规矩，换上去就会出 bug（违反里氏替换原则）。
 * 这张“膨胀立减券”跟打折券压根不是同一种东西，却硬要用 extends 认 Coupon 当爸爸，
 * 更糟的是重写 calcPrice 后忘了守住“最低 0 元”的底线，直接把 30 元商品减 50 元算成了 -20.0 元！
 */
public class InflationCoupon extends Coupon {

    // 膨胀后能直接减掉的金额（比如 50 元）；final 贴了封条，发券后不准改面额
    private final double deduction;

    // 构造方法：为了凑合认 Coupon 当爸爸，被迫先糊弄着调一句 super(1.0)（假装打 10 折不打折）
    public InflationCoupon(double deduction) {
        // 这一行其实就是硬凑的信号——膨胀券根本不用 discount 字段，继承来纯属多余！
        super(1.0);
        // 把真正要用的直减金额存起来
        this.deduction = deduction;
    }

    @Override
    public double calcPrice(double originalPrice) {
        // 【大事故爆雷行！】爸爸承诺绝不算出负数，但这里直接相减且忘了用 Math.max(..., 0.0) 保底！
        // 结果 30 元商品用 50 元膨胀券算出了 -20.0 元，收银台一扣负数，反而给顾客白白倒贴了 20 元余额！
        return originalPrice - this.deduction;
    }
}
