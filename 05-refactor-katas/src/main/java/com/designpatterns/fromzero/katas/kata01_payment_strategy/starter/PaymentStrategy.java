package com.designpatterns.fromzero.katas.kata01_payment_strategy.starter;

/**
 * 【第 1 关练手场 · 支付方式“标准插头”说明书（接口）】
 * 你好呀！我是一个 interface（接口），你可以把我当成超市收银台留好的“统一插线板插孔”。
 * 只要任何一种新付款方式（支付宝、微信、银联，甚至未来新来的数字人民币）按我定好的规矩做出“插头”，
 * 就能直接插到收银台上干活，再也不用把收银台拆开重写啦！
 */
public interface PaymentStrategy {

    // TODO [给你的小线索]: 每个支付方式都要能报出自己的“名字暗号”（比如 "ALIPAY"），收银台才能按暗号找到它。
    String channelCode();

    // TODO [给你的小线索]: 真正算手续费、打印小票的活儿应该交给各个支付策略自己干，不要全塞在 PaymentService 的大 if-else 里。
    PaymentReceipt pay(PaymentRequest request);
}
