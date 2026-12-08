package com.designpatterns.fromzero.katas.kata01_payment_strategy.reference;

/**
 * 【第 1 关参考答案 · 微信支付专属收费员】
 * 和支付宝一样，它也插在 PaymentStrategy 这个统一接口上，只专心管微信自己的算账规矩。
 * 就算现在它和支付宝费率恰好一样，拆开写也能保证将来“微信搞活动改费率”时互不打架！
 */
public class WechatPayStrategy implements PaymentStrategy {

    @Override
    public String channelCode() {
        // 亮出招牌：我是 "WECHAT" 通道
        return "WECHAT";
    }

    @Override
    public PaymentReceipt pay(PaymentRequest request) {
        // 微信规则：VIP 免手续费，普通顾客收 0.6% 并四舍五入保留两位小数
        double fee = request.vip() ? 0.0 : Math.round(request.amount() * 0.006 * 100.0) / 100.0;
        // 扣费完成，打出状态为 "PAID" 的小票
        return new PaymentReceipt(request.orderId(), channelCode(), request.amount(), fee, "PAID");
    }
}
