package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

/**
 * 【直减 20 元优惠券】一枚独立的小积木，只管“立减 20 块”这一种算法。
 * implements CouponStrategy 表示“签了优惠券统一合同”，以后改直减额度也只会动这一个文件。
 */
public class FixedCoupon implements CouponStrategy {

    // 原价直接减去 20 元；Math.max(..., 0.0) 用来守住底线：商品就算只卖 10 块，减完最低也是 0 元，绝不能倒贴钱！
    @Override
    public double calculate(double amount) {
        return Math.max(amount - 20.0, 0.0);
    }
}
