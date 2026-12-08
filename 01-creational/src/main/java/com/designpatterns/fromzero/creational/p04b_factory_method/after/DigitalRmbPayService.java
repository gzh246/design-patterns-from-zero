package com.designpatterns.fromzero.creational.p04b_factory_method.after;

/**
 * 【角色介绍·新加盟的数字人民币收银员（重构后）】后期扩展的新支付员工！
 *
 * 看工厂方法有多香：新加数字人民币时，只需要新建这个员工类和旁边的 DigitalRmbFactory，
 * 支付宝、微信、银联老代码和总调度台一个标点符号都不用改！
 */
public class DigitalRmbPayService implements PayService {
    // 按合同实现数字人民币收款并返回小票
    @Override
    public String pay(double amount) {
        return "DIGITAL_RMB:" + amount;
    }

    // 按合同报出自己的工牌名 "digital_rmb"
    @Override
    public String channelName() {
        return "digital_rmb";
    }
}
