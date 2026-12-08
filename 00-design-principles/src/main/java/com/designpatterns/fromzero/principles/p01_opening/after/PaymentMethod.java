package com.designpatterns.fromzero.principles.p01_opening.after;

/**
 * 【统一规格的支付插座】把“经常变化的具体支付方式”单独拆成一份标准合同。
 * 什么是 interface（接口）？就像墙上统一规格的三孔插座，它只规定“想插进来的电器必须会干哪几件事”。
 * 以后不管是支付宝、微信，还是新来的“先用后付”，只要签了这份合同，就能直接插上收银台使用，不用改老代码！
 */
public interface PaymentMethod {

    // 规矩 1：报出你的渠道代号（比如 "ALIPAY"、"WECHAT"），收银台靠这个名字找到你
    String channelCode();

    // 规矩 2：拿着顾客的付款单（request）自己完成扣款，并算出这一笔要收多少手续费
    double executePay(PaymentRequest request);
}
