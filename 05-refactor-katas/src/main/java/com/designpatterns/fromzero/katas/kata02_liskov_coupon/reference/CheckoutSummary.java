package com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference;

/**
 * 【第 2 关参考答案 · 用券结账明细卡】
 * 结账完成后打印给顾客的“小账单”。
 * 用 Java 的 record（只读塑封卡）装下 4 个关键数字，出账后不可被篡改，读起来也一目了然。
 *
 * @param couponCode       使用的优惠券代号（如 "FIXED"、"PERCENT"、"INFLATION"）
 * @param originalAmount   商品打折前的原价（元）
 * @param payableAmount    经过优惠券 + 收银台夹板兜底后的最终应付金额（保证在 0 到原价之间）
 * @param remainingBalance 钱包扣款后还剩下的余额（元）
 */
public record CheckoutSummary(String couponCode, double originalAmount, double payableAmount, double remainingBalance) {
}
