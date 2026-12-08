package com.designpatterns.fromzero.katas.kata01_payment_strategy.reference;

/**
 * 【第 1 关参考答案 · 支付宝专属收费员】
 * 把原来挤在 PaymentService 里那一段 if ("ALIPAY") 单独请出来，安了一个干净独立的小工位。
 * 好处：以后支付宝费率调整，只需改这一个小文件，完全不会手滑误伤微信和银联！
 */
public class AlipayStrategy implements PaymentStrategy {

    @Override
    public String channelCode() {
        // 报上名号：登记到总台字典时，大家就能通过 "ALIPAY" 找到我
        return "ALIPAY";
    }

    @Override
    public PaymentReceipt pay(PaymentRequest request) {
        // 支付宝规则：VIP 享 0 手续费；普通顾客按 0.6% 算，先乘 100 四舍五入再除 100，精准保留到“分”
        // 注意：这里不用再写一遍 if (amount <= 0)，因为总台大门已经统一拦过一遍啦！
        double fee = request.vip() ? 0.0 : Math.round(request.amount() * 0.006 * 100.0) / 100.0;
        // 用 channelCode() 而不是再次手写 "ALIPAY"，避免拼写不一致
        return new PaymentReceipt(request.orderId(), channelCode(), request.amount(), fee, "PAID");
    }
}
