package com.designpatterns.fromzero.principles.p01_opening.after;

/**
 * 【支付宝独立插件】只管支付宝自己的规矩，别的渠道一概不管！
 * implements PaymentMethod 的意思是：我签了“统一支付合同”，保证照着合同把活干出来。
 * 以后就算支付宝活动规则天天变，也只需要改这一个小小文件，完全不会误伤微信、银联或花呗。
 */
public class AlipayMethod implements PaymentMethod {

    // @Override 是给 Java 编译器看的“核对章”，确认咱们真的按合同要求实现了 channelCode 方法
    @Override
    public String channelCode() {
        // 向收银台自报家门：我的代号叫 "ALIPAY"
        return "ALIPAY";
    }

    @Override
    public double executePay(PaymentRequest request) {
        // 支付宝专属福利：如果对方是 VIP 且金额超过 500 元，直接免手续费（0 元）
        if (request.vipUser() && request.amount() > 500) {
            return 0.0;
        }
        // 普通情况：老老实实按付款金额的千分之六（0.6%）算手续费
        return request.amount() * 0.006;
    }
}
