package com.designpatterns.fromzero.katas.kata01_payment_strategy.starter;

/**
 * 【第 1 关练手场 · 付款小票（收据）】
 * 你好呀！当收银台扣完钱后，机器就会吐出我这张“购物小票”，交给顾客留作凭证。
 * 我同样是一个 record（塑封数据盒），打印出来之后就不能再涂改啦。
 *
 * @param orderId    对应的订单编号，方便顾客核对是哪笔单子
 * @param channel    实际用来付款的渠道大名（统一写成大写，比如 "ALIPAY"）
 * @param paidAmount 顾客实付的商品金额（元）
 * @param fee        这次付款额外收取的通道手续费（元，VIP 在支付宝/微信可以免单成 0.0）
 * @param status     付款结果状态（成功时固定写 "PAID"，表示“已付款”）
 */
public record PaymentReceipt(String orderId, String channel, double paidAmount, double fee, String status) {
}
