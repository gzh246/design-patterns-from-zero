package com.designpatterns.fromzero.principles.p01_opening.after;

/**
 * 【付款成功小票】付完钱后打印给顾客的正式回执凭证。
 * 它也是 record（塑封好的数据小卡片）：一旦印出来，里面的金额、手续费和状态全都是只读的，
 * 天生就能防止别人拿到小票后偷偷把“未支付”改成“已支付”或把手续费改小。
 */
// 小票上印着 5 项结果：实际走的渠道、订单号、应付金额、扣了多少手续费、最终状态（如 "PAID"）
public record PaymentReceipt(String channel, String orderId, double amount, double fee, String status) {
}
