package com.designpatterns.fromzero.principles.p01_opening.after;

/**
 * 【银联支付独立插件】专门负责银联卡的算费规则，和别的渠道完全互不打扰。
 * implements 表示“签了 PaymentMethod 统一支付合同”，照着标准接口干活即可接入收银台。
 */
public class UnionPayMethod implements PaymentMethod {

    // 按合同自报家门：收银台看到 "UNIONPAY" 就会找到我
    @Override
    public String channelCode() {
        return "UNIONPAY";
    }

    // 按合同算手续费：银联收千分之五（0.5%），但 Math.min(..., 20.0) 给它加了“20 元封顶”保护
    @Override
    public double executePay(PaymentRequest request) {
        return Math.min(request.amount() * 0.005, 20.0);
    }
}
