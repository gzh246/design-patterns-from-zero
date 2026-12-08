package com.designpatterns.fromzero.creational.p04b_factory_method.after;

/**
 * 【角色介绍·银联专属小车间】只造银联收银员的独立工厂（UnionPayFactory）。
 *
 * 签了 PayFactory 加盟合同，专心生产 UnionPayService。
 */
public class UnionPayFactory implements PayFactory {
    // 向总调度台报上自家招牌："unionpay"
    @Override
    public String payType() {
        return "unionpay";
    }

    // 专属生产线：直接 new 出一位银联收银员
    @Override
    public PayService create() {
        return new UnionPayService();
    }
}
