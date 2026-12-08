package com.designpatterns.fromzero.structural.p12_bridge.before;

/**
 * 【角色自我介绍 · 反面教材版（3×2=6 台焊死一体机之 1）】
 * 嗨，我是“即时付遥控器 + 微信电视”焊死在一起的 1 号一体机！
 * 我只能用微信做即时付款，既不能换给支付宝用，也不能拿去做分期付款——
 * 哪天微信接口改了，所有带 Wechat 的一体机都得一个个拆开重修！
 */
public class InstantWechat implements LegacyPayment {
    @Override
    public String pay(String orderId, double amount) {
        // 死板地把“即时模式”和“微信渠道”硬拼在一条字符串里一起执行
        return "INSTANT@WECHAT:" + orderId + "=" + amount;
    }
}
