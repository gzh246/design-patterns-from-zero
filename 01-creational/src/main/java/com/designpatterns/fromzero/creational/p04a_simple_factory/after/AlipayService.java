package com.designpatterns.fromzero.creational.p04a_simple_factory.after;

/**
 * 【角色介绍·支付宝收银员（重构后）】专门干支付宝收付款活儿的具体员工。
 *
 * 重构后它由 PaymentFactory 车间统一派出，业务柜台再也不用自己手动 new AlipayService() 啦！
 */
public class AlipayService implements PayService {
    // 按合同完成支付宝收款
    @Override
    public String pay(double amount) {
        return "ALIPAY_PAY:" + amount;
    }

    // 按合同完成支付宝退款
    @Override
    public String refund(double amount) {
        return "ALIPAY_REFUND:" + amount;
    }

    // 按合同报出自己的工牌名 "alipay"
    @Override
    public String channelName() {
        return "alipay";
    }
}
