package com.designpatterns.fromzero.creational.p04a_simple_factory.before;

/**
 * 【角色介绍·微信收银员（反例包）】专门处理微信支付收款和退款的员工。
 *
 * 它同样签了 PayService 统一收银合同；在反例里被四个业务窗口各自用 new 硬塞进代码里。
 */
public class WechatService implements PayService {
    // 按合同实现“收款”动作：走微信通道扣钱并返回小票
    @Override
    public String pay(double amount) {
        return "WECHAT_PAY:" + amount;
    }

    // 按合同实现“退款”动作：走微信通道把钱退回给客人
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
