package com.designpatterns.fromzero.creational.p04a_simple_factory.before;

/**
 * 【角色介绍·银联收银员（反例包）】专门处理银联刷卡收款和退款的员工。
 *
 * 签了 PayService 统一收银合同，在反例里由各个业务方法通过 if-else 重复创建。
 */
public class UnionPayService implements PayService {
    // 按合同实现“收款”：用银联通道收钱并返回小票
    @Override
    public String pay(double amount) {
        return "UNIONPAY_PAY:" + amount;
    }

    // 按合同实现“退款”：用银联通道原路退钱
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
