package com.designpatterns.fromzero.creational.p04a_simple_factory.after;

/**
 * 【角色介绍·数字人民币收银员（重构后）】新上线的支付渠道员工。
 *
 * 这一次只要在 PaymentFactory 唯一车间里加上它一行，
 * 下单、退款、对账、查状态 4 个柜台就会同时自动认识它，再也不会出现漏改事故！
 */
public class DigitalRmbService implements PayService {
    // 按合同完成数字人民币收款
    @Override
    public String pay(double amount) {
        return "DIGITAL_RMB_PAY:" + amount;
    }

    // 按合同完成数字人民币退款
    @Override
    public String refund(double amount) {
        return "DIGITAL_RMB_REFUND:" + amount;
    }

    // 按合同报出自己的工牌名 "digital_rmb"
    @Override
    public String channelName() {
        return "digital_rmb";
    }
}
