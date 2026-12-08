package com.designpatterns.fromzero.creational.p04a_simple_factory.after;

/**
 * 【角色介绍·银联收银员（重构后）】专门干银联刷卡收款和退款的具体员工。
 *
 * 交由 PaymentFactory 统一创建和派发，业务柜台不直接接触这个具体类。
 */
public class UnionPayService implements PayService {
    // 按合同完成银联收款
    @Override
    public String pay(double amount) {
        return "UNIONPAY_PAY:" + amount;
    }

    // 按合同完成银联退款
    @Override
    public String refund(double amount) {
        return "UNIONPAY_REFUND:" + amount;
    }

    // 按合同报出自己的工牌名 "unionpay"
    @Override
    public String channelName() {
        return "unionpay";
    }
}
