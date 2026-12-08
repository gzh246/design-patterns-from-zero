package com.designpatterns.fromzero.creational.p04a_simple_factory.before;

/**
 * 【角色介绍·新来的数字人民币收银员（反例包）】后来才新上线的支付方式！
 *
 * 它本身能力很齐全（收钱、退钱、报工牌都会），但在反例的 ScatteredPaymentService 里，
 * 粗心的开发者只记得把它加进了“下单”和“查状态”，却忘了加进“退款”和“对账”，闹出了“能付钱不能退钱”的事故！
 */
public class DigitalRmbService implements PayService {
    // 按合同实现“收款”：走数字人民币通道收款
    @Override
    public String pay(double amount) {
        return "DIGITAL_RMB_PAY:" + amount;
    }

    // 按合同实现“退款”：这位员工其实会退钱，只是在反例里退款窗口忘了叫他上岗！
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
