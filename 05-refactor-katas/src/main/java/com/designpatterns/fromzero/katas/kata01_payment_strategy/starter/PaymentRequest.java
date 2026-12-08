package com.designpatterns.fromzero.katas.kata01_payment_strategy.starter;

/**
 * 【第 1 关练手场 · 付款申请单】
 * 你好呀！我是顾客递给收银员的一张“付款小纸条”。
 * Java 里的 record（记录类）就像一张“塑封好的表格”：
 * 只要把下面 4 个格子填好，Java 就会自动帮你配齐读取方法，而且塑封后谁也不能偷偷篡改里面的数字！
 *
 * @param channel 顾客选的付款方式（比如 "ALIPAY" 支付宝、"WECHAT" 微信、"UNIONPAY" 银联）
 * @param orderId 这笔购物订单的唯一编号（就像排队取餐号，比如 "ORD-101"）
 * @param amount  准备付多少钱（单位：元，注意坏人可能会故意填 0 或负数来捣乱哦）
 * @param vip     这位顾客是不是商店的 VIP 会员（true 是会员，false 普通顾客）
 */
public record PaymentRequest(String channel, String orderId, double amount, boolean vip) {
}
