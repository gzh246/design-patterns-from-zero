package com.designpatterns.fromzero.creational.p04b_factory_method.after;

/**
 * 【角色介绍·支付宝专属小车间】只造支付宝收银员的独立工厂（AlipayFactory）。
 *
 * 以后微信或海外团队怎么折腾，都不用打开这个文件，彻底做到“各扫门前雪、互不踩脚”！
 */
public class AlipayFactory implements PayFactory {
    // 向总调度台报上自家招牌："alipay"
    @Override
    public String payType() {
        return "alipay";
    }

    // 专属生产线：干脆利落只 new 一个支付宝收银员，一行 if-else 都没有！
    @Override
    public PayService create() {
        return new AlipayService();
    }
}
