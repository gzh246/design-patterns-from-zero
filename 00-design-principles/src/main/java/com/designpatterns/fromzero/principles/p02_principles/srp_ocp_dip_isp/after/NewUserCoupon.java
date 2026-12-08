package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

/**
 * 【新人专享半价券】一枚独立的小积木，只管“新用户首单打 5 折”的算价规则。
 * implements CouponStrategy 表示“签了优惠券统一合同”，直接递给算价服务就能生效。
 */
public class NewUserCoupon implements CouponStrategy {

    // 按合同算出折后价：原价乘以 0.5，直接砍一半（比如 100 元变 50 元）
    @Override
    public double calculate(double amount) {
        return amount * 0.5;
    }
}
