package com.designpatterns.fromzero.labs.lab02_four_wrappers.adapter;

/**
 * 【角色自我介绍】“说外语”的第三方快递公司工具（被适配者）
 *
 * 它就像从国外买来的电器插头，跟我们系统里的 Shipping 完全对不上：
 * - 方法名不叫 ship，叫 deliverPackage；
 * - 我们习惯说“公斤（double）”，它只听得懂“整数克（int grams）”；
 * - 连参数的摆放顺序都和我们反着来！
 * 既然改不了别人的代码，就得找个“转接头翻译官” ShippingAdapter 来帮忙。
 */
public class ThirdPartyLogisticsSdk {

    // 第三方快递公司自己的发货口令：先地址、再重量（克）、最后才是订单号
    public String deliverPackage(String destAddress, int grams, String bizRef) {
        // 拼出一张带 "3P[...]" 标志的第三方快递回执单
        return "3P[" + bizRef + "->" + destAddress + "," + grams + "g]";
    }
}
