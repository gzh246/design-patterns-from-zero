package com.designpatterns.fromzero.behavioral.p23_mediator.after;

/**
 * 【角色自我介绍：优惠券同学（页面控件 2 号）】
 *
 * 他只管记住顾客挑了一张减多少钱的优惠券（比如减 30 元）。
 * 以前在乱成蜘蛛网的旧代码里，他一换券就乱拉积分和按钮，搞得错漏百出；
 * 现在他乖多了：只改自己的面额，然后举手报告班长，让班长按顺序安排后续重算！
 */
public class CouponComponent extends PageComponent {

    /** 当前选中优惠券的抵扣金额，默认没用券所以是 0 元。 */
    private double discount = 0.0;

    /**
     * 顾客挑选了一张新的优惠券。
     */
    public void selectCoupon(double discount) {
        // 优惠券金额不能是负数（哪有用了券反而多交钱的道理），遇到负数立刻拒绝
        if (discount < 0) {
            throw new IllegalArgumentException("Coupon discount must be non-negative");
        }
        // 记下新的优惠金额
        this.discount = discount;
        // 自己改完立刻向班长举手报告“优惠券变了”，由班长按严格顺序安排：总价 → 积分 → 提交按钮
        notifyChanged();
    }

    public double getDiscount() {
        return discount;
    }
}
