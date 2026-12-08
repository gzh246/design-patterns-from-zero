package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

/**
 * 【改良版算价台】以后加新玩法只需加新类，不用改老代码（开闭原则）。
 * 它彻底扔掉了那串臭长的 if-else，只认 CouponStrategy 这张“统一优惠券合同”。
 * 以后加满减券、拼团券甚至临时传一段小公式进来，这个算价台一行源码都不用动！
 */
public class CouponPricingService {

    // 拿着顾客递过来的优惠券（strategy）和商品原价，直接请优惠券自己算出折后价
    public double applyCoupon(CouponStrategy strategy, double originalAmount) {
        return strategy.calculate(originalAmount);
    }
}
