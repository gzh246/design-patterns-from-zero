package com.designpatterns.fromzero.katas.kata01_payment_strategy.reference;

/**
 * 【第 1 关参考答案 · 付款小票（收据）】
 * 结账成功后由具体支付策略打印出来的“成交凭证”。
 * 用 record 包装成只读对象，顾客和后续对账系统都能放心读取，不怕小票上的数字被意外改写。
 *
 * @param orderId    订单号
 * @param channel    规范化后的大名渠道码（如 "ALIPAY"）
 * @param paidAmount 实际支付的商品金额（元）
 * @param fee        本次计算出的通道手续费（元）
 * @param status     支付状态（成功固定为 "PAID"）
 */
public record PaymentReceipt(String orderId, String channel, double paidAmount, double fee, String status) {
}
