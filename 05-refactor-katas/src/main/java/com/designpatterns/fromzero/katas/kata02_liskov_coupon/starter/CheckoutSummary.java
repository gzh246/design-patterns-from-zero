package com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter;

/**
 * 【第 2 关练手场 · 用券结账明细卡】
 * 你好呀！我是结完账后打印给顾客看的一张“小账单”，上面清清楚楚记录着这次用优惠券省了多少钱、钱包还剩多少钱。
 * 用 Java 的 record（塑封数据卡）做成，写好之后就不能被别人偷偷涂改上面的数字啦。
 *
 * @param couponCode       这次用了哪一种优惠券的代号（比如 "FIXED"、"PERCENT"、"INFLATION"）
 * @param originalAmount   商品还没用券时的原价（元）
 * @param payableAmount    用完券后，顾客实际需要掏出来的钱（正常应该在 0 元到原价之间哦）
 * @param remainingBalance 扣完钱之后，顾客电子钱包里还剩下多少钱（元）
 */
public record CheckoutSummary(String couponCode, double originalAmount, double payableAmount, double remainingBalance) {
}
