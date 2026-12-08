package com.designpatterns.fromzero.creational.p04b_factory_method.after;

/**
 * 【角色介绍·新开张的数字人民币专属小车间】后期扩展的新工厂！
 *
 * 只要把它建好、送到 PaymentDispatcher.register(PayFactory) 前台登记一下，
 * 整个商城立刻就能收数字人民币，零改动老代码、绝不会误伤已有功能！
 */
public class DigitalRmbFactory implements PayFactory {
    // 向总调度台报上自家招牌："digital_rmb"
    @Override
    public String payType() {
        return "digital_rmb";
    }

    // 专属生产线：直接 new 出一位数字人民币收银员
    @Override
    public PayService create() {
        return new DigitalRmbPayService();
    }
}
