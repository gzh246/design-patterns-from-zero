package com.designpatterns.fromzero.creational.p04b_factory_method.after;

/**
 * 【角色介绍·支付宝收银员（重构后）】由 AlipayFactory 专属车间负责造出来的员工。
 *
 * 签了 PayService 合同，专心处理支付宝收款，完全不管别的支付渠道长什么样。
 */
public class AlipayService implements PayService {
    // 按合同实现支付宝收款
    @Override
    public String pay(double amount) {
        return "ALIPAY:" + amount;
    }

    // 按合同报出自己的工牌名 "alipay"
    @Override
    public String channelName() {
        return "alipay";
    }
}
