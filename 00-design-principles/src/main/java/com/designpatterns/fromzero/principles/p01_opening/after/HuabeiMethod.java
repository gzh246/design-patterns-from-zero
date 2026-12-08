package com.designpatterns.fromzero.principles.p01_opening.after;

/**
 * 【花呗支付独立插件】专门负责花呗分期/信用支付的算费规则。
 * implements 表示“签了 PaymentMethod 统一支付合同”，只要遵守合同里的两个方法就能随时插拔。
 */
public class HuabeiMethod implements PaymentMethod {

    // 按合同报出自己的名字：我的渠道代号叫 "HUABEI"
    @Override
    public String channelCode() {
        return "HUABEI";
    }

    // 按合同算手续费：花呗费率稍高，按付款金额的百分之一点二（1.2%）收取
    @Override
    public double executePay(PaymentRequest request) {
        return request.amount() * 0.012;
    }
}
