package com.designpatterns.fromzero.creational.p04b_factory_method.before;

/**
 * 【角色介绍·支付宝收银员（反例包）】老牌国内支付员工之一。
 *
 * 它被硬写死在 RigidSimpleFactory 的 if-else 名单里，虽然自己干活没问题，
 * 但因为所有渠道挤在同一份名单里，每次来新同事大家都得挤去改同一段代码。
 */
public class AlipayService implements PayService {
    // 按合同实现收款：用支付宝扣钱并返回小票
    @Override
    public String pay(double amount) {
        return "ALIPAY:" + amount;
    }
}
