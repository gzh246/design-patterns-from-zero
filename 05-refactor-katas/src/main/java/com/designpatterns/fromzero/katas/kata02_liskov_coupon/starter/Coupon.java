package com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter;

/**
 * 【第 2 关练手场 · 优惠券“总约定”（接口）】
 * 你好呀！我是所有优惠券都必须签字的“入职合同”。
 * 不管是满减券、打折券，还是听起来很炫酷的膨胀券，只要敢说自己是 Coupon，
 * 就必须守住共同底线：凡是能放父接口的地方，换上任何一张具体优惠券都不能把系统搞炸！
 */
public interface Coupon {

    // 报出这张优惠券的品类代号，比如 "FIXED" 或 "INFLATION"
    String code();

    // TODO [给你的小线索]: 想一想所有优惠券共同的“底线规矩”是什么？
    // 当商品原价 >= 0 时，算出来的折后应付金额，绝对不能小于 0（最多免单），也不能超过原价（不能越打折越贵）！
    double applyDiscount(double orderAmount);
}
