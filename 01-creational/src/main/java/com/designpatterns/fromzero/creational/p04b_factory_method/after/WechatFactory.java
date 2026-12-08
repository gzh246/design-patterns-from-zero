package com.designpatterns.fromzero.creational.p04b_factory_method.after;

/**
 * 【角色介绍·微信专属小车间】只造微信收银员的独立工厂（WechatFactory）。
 *
 * 签了 PayFactory 加盟合同，只管生产自家的 WechatService，和别的渠道井水不犯河水。
 */
public class WechatFactory implements PayFactory {
    // 向总调度台报上自家招牌："wechat"
    @Override
    public String payType() {
        return "wechat";
    }

    // 专属生产线：直接 new 出一位微信收银员
    @Override
    public PayService create() {
        return new WechatService();
    }
}
