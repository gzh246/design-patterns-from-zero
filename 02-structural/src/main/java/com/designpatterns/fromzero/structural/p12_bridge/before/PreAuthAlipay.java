package com.designpatterns.fromzero.structural.p12_bridge.before;

/**
 * 【角色自我介绍 · 反面教材版（3×2=6 台焊死一体机之 4）】
 * 嗨，我是“预授权遥控器 + 支付宝电视”焊死在一起的 4 号一体机！
 * 想在支付宝上也用预授权？在没有桥接模式的旧世界里，只能再抄一遍造个新类！
 */
public class PreAuthAlipay implements LegacyPayment {
    @Override
    public String pay(String orderId, double amount) {
        // 把“预授权模式”和“支付宝渠道”硬绑定在一起
        return "PRE_AUTH@ALIPAY:" + orderId + "=" + amount;
    }
}
