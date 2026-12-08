package com.designpatterns.fromzero.katas.kata01_payment_strategy.reference;

/**
 * 【第 1 关参考答案 · 支付策略接口（收银台的“万能插孔”）】
 * 为什么要多写这么一个看起来只有两行代码的接口？
 * 想象一下插座和插头：收银总台（PaymentService）只认这个统一的“两脚插孔”，
 * 不管里面插的是支付宝、微信、银联，还是明年才发明的“火星币”，只要按这两条规矩做好插头，
 * 就能即插即用，总台一行代码都不用改！这就是策略模式“扩展新渠道不改老代码”的威力。
 */
public interface PaymentStrategy {

    /**
     * 亮出自己的渠道招牌暗号（比如 "ALIPAY"），总台会拿它当字典目录的索引词。
     */
    String channelCode();

    /**
     * 执行本渠道专属的算费与开小票逻辑（进入这里前，总台已经把空订单、负数金额等坏数据挡在门外啦）。
     */
    PaymentReceipt pay(PaymentRequest request);
}
