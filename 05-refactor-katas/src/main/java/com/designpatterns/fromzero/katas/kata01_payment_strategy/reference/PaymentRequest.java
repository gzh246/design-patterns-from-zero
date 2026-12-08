package com.designpatterns.fromzero.katas.kata01_payment_strategy.reference;

/**
 * 【第 1 关参考答案 · 付款申请单】
 * 顾客结账时递给收银总台的“数据小纸条”。
 * 为什么用 Java 的 record？因为它天然不可修改，像盖了透明塑封膜一样：
 * 既省去了手写一堆 getter 方法的麻烦，又保证了传递过程中金额和订单号不会被中途篡改。
 *
 * @param channel 付款渠道代号（如 "ALIPAY"、"WECHAT"、"UNIONPAY"，大小写不限，总台会帮着转大写）
 * @param orderId 订单编号（用来追踪是哪一笔买单）
 * @param amount  付款金额（元，必须大于 0）
 * @param vip     是否为 VIP 会员（决定在支付宝/微信能不能免手续费）
 */
public record PaymentRequest(String channel, String orderId, double amount, boolean vip) {
}
