package com.designpatterns.fromzero.principles.p01_opening.after;

/**
 * 【微信支付独立插件】专门负责微信支付的算费规则。
 * implements 表示“签了 PaymentMethod 这份统一合同”，所以能像插头一样直接插进 PaymentProcessor 收银台里。
 */
public class WechatPayMethod implements PaymentMethod {

    // 按合同报出自己的渠道代号，方便收银台在通讯录里登记和查找
    @Override
    public String channelCode() {
        return "WECHAT";
    }

    // 按合同完成扣款算费：微信目前统一收千分之六（0.6%）的手续费
    @Override
    public double executePay(PaymentRequest request) {
        return request.amount() * 0.006;
    }
}
