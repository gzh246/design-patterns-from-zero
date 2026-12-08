package com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference;

/**
 * 【第 2 关参考答案 · 优惠券“铁律合同”（接口）】
 * 用大白话说，所有优惠券都必须“说话算话”：
 * 既然接口答应了“给你商品原价，我还你一个不小于 0、不超过原价的折后价”，
 * 那所有签了这份合同的子类（满减券、打折券、膨胀券）就都必须严格遵守，
 * 这样收银员才能放心地把它们互相替换，绝不会被某个不守规矩的子类暗算！
 */
public interface Coupon {

    /**
     * 亮出这张优惠券的品类招牌（例如 "FIXED"、"PERCENT"、"INFLATION"）。
     */
    String code();

    /**
     * 根据商品原价计算折后应付金额。
     * 所有实现必须守住底线规矩：当 orderAmount >= 0 时，返回值必须满足 0 <= 返回值 <= orderAmount。
     */
    double applyDiscount(double orderAmount);
}
