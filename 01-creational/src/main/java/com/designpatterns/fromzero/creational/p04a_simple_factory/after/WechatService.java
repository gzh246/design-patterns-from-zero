package com.designpatterns.fromzero.creational.p04a_simple_factory.after;

/**
 * 【角色介绍·微信收银员（重构后）】专门干微信支付收款和退款的具体员工。
 *
 * 同样交由 PaymentFactory 统一派工，业务层只需要面对 PayService 接口。
 */
public class WechatService implements PayService {
    // 按合同完成微信收款
    @Override
    public String pay(double amount) {
        return "WECHAT_PAY:" + amount;
    }

    // 按合同完成微信退款
    @Override
    public String refund(double amount) {
        return "WECHAT_REFUND:" + amount;
    }

    // 按合同报出自己的工牌名 "wechat"
    @Override
    public String channelName() {
        return "wechat";
    }
}
