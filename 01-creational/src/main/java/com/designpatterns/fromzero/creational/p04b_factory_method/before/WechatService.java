package com.designpatterns.fromzero.creational.p04b_factory_method.before;

/**
 * 【角色介绍·微信收银员（反例包）】老牌国内支付员工之一。
 *
 * 同样被硬编码写死在 RigidSimpleFactory 的分支名单里。
 */
public class WechatService implements PayService {
    // 按合同实现收款：用微信通道扣钱并返回小票
    @Override
    public String pay(double amount) {
        return "WECHAT:" + amount;
    }
}
