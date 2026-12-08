package com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference;

/**
 * 【第 2 关参考答案 · 戴着“双保险护目镜”的优惠券收银员】
 * 看完这里你会感叹“原来真正的工程防线要建好几层！”：
 * - 第 1 层防线：自家的每张 Coupon 自己守规矩，算完绝不小于 0。
 * - 第 2 层防线（就在这里！）：就算以后别人塞进来一张不讲武德的外部“流氓优惠券”强行返回 -99 元，
 *   收银员也会用上下夹板把应付金额死死夹在 [0, 原价] 之间，绝不让怪数字流进钱包！
 * - 第 3 层防线：UserWallet 保险柜自己也严查负数和余额不足。
 */
public class CouponCheckoutService {

    public CheckoutSummary checkout(UserWallet wallet, Coupon coupon, double orderAmount) {
        // 入口安检 1：没带钱包或者没带优惠券，直接拒绝结账
        if (wallet == null || coupon == null) {
            throw new IllegalArgumentException("钱包与优惠券不能为空");
        }
        // 入口安检 2：把负数或者算出错产生的非法小数挡在门外
        if (orderAmount < 0 || Double.isNaN(orderAmount) || Double.isInfinite(orderAmount)) {
            throw new IllegalArgumentException("订单金额不能为负数");
        }
        // 先让优惠券算出原始折后价（哪怕是外部不守规矩的“流氓券”返回了 -99.0）
        double rawPayable = coupon.applyDiscount(orderAmount);
        // 夹板兜底：先用 Math.max(0.0, rawPayable) 把负数垫高到 0.0，再用 Math.min(orderAmount, ...) 保证不会比原价还贵
        double payable = Math.min(orderAmount, Math.max(0.0, rawPayable));
        // 拿着干干净净的应付金额去钱包扣款，并打印最终明细卡
        wallet.deduct(payable);
        return new CheckoutSummary(coupon.code(), orderAmount, payable, wallet.getBalance());
    }
}
