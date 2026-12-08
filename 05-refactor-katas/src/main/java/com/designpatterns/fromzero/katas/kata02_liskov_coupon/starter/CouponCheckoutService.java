package com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter;

/**
 * 【第 2 关练手场 · “太老实”的优惠券收银员】
 * 你好呀！我负责拿顾客的钱包和优惠券一起结账。但我现在太单纯啦，优惠券算出来多少钱我就傻傻地让钱包扣多少钱！
 * 万一某张坏掉的膨胀券（或者第三方写的一张“流氓优惠券”）算出个 -99 元，我居然也会直接拿去扣钱包！
 */
public class CouponCheckoutService {

    public CheckoutSummary checkout(UserWallet wallet, Coupon coupon, double orderAmount) {
        // TODO [给你的小线索]: 动手前先看看门口有没有设安检！如果 wallet 或 coupon 是 null，或者商品原价 orderAmount < 0（或算出错产生的非法小数），是不是该直接拦下报错？
        // TODO [给你的小线索]: 就算自家优惠券都修好了，万一以后别人塞进来一张故意返回 -99.0 的“流氓 Coupon”呢？
        // 想想怎么在收银台这里加一道“上下夹板”，把应付金额死死限制在 [0.0, orderAmount] 之间！
        double payable = coupon.applyDiscount(orderAmount);
        // 把算出来的应付金额交给钱包去扣款（现在如果 payable 是负数，钱包就会惨遭倒充！）
        wallet.deduct(payable);
        // 打包生成结账小账单返回给顾客
        return new CheckoutSummary(coupon.code(), orderAmount, payable, wallet.getBalance());
    }
}
