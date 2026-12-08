package com.designpatterns.fromzero.creational.p04a_simple_factory.before;

/**
 * 【角色介绍·支付宝收银员（反例包）】专门处理支付宝收钱和退钱的员工。
 *
 * implements PayService 表示它签了“统一收银合同”，保证会收款、退款和报渠道名。
 * 在反例代码里，各个业务窗口都要自己亲自 new AlipayService()，非常容易到处漏改。
 */
public class AlipayService implements PayService {
    // @Override = 向编译器举手保证：“我真的按合同要求把 pay 方法写好了，没拼错名字！”
    @Override
    public String pay(double amount) {
        // 用支付宝渠道收款，并拼出一张回执小票
        return "ALIPAY_PAY:" + amount;
    }

    @Override
    public String refund(double amount) {
        // 用支付宝渠道给客人退钱，返回退款回执
        return "ALIPAY_REFUND:" + amount;
    }

    @Override
    public String channelName() {
        // 报出自己的英文工牌号，供对账和状态查询使用
        return "alipay";
    }
}
