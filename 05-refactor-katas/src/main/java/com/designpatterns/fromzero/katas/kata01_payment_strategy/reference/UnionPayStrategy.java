package com.designpatterns.fromzero.katas.kata01_payment_strategy.reference;

/**
 * 【第 1 关参考答案 · 银联专属收费员】
 * 还记得练手场里那个漏掉负数校验、让坏人 -50 元直接支付成功的银联分支吗？
 * 拆成独立策略后，坏数据的门禁统一交给总台（PaymentService）看守，
 * 我只需要安心算好银联的 0.3% 手续费就行，再也不会因为复制粘贴漏代码而闯祸！
 */
public class UnionPayStrategy implements PaymentStrategy {

    @Override
    public String channelCode() {
        // 亮出招牌：我是 "UNIONPAY" 银联通道
        return "UNIONPAY";
    }

    @Override
    public PaymentReceipt pay(PaymentRequest request) {
        // 银联规则：无论是不是 VIP，统一按 0.3% 计算手续费，保留到分
        double fee = Math.round(request.amount() * 0.003 * 100.0) / 100.0;
        // 爽快打印“已付款”小票
        return new PaymentReceipt(request.orderId(), channelCode(), request.amount(), fee, "PAID");
    }
}
