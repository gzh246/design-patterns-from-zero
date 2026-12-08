package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

/**
 * 【8 折百分比优惠券】一枚独立的小积木，只管“打八折”这一种算法。
 * implements CouponStrategy 表示“我签了优惠券统一合同，保证能算出折后价”。
 */
public class PercentCoupon implements CouponStrategy {

    // 按合同把原价乘以 0.8（比如 100 元的商品打完 8 折只要 80 元）
    @Override
    public double calculate(double amount) {
        return amount * 0.8;
    }
}
