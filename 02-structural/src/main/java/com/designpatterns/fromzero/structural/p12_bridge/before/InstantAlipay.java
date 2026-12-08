package com.designpatterns.fromzero.structural.p12_bridge.before;

/**
 * 【角色自我介绍 · 反面教材版（3×2=6 台焊死一体机之 2）】
 * 嗨，我是“即时付遥控器 + 支付宝电视”焊死在一起的 2 号一体机！
 * 你看我跟隔壁的 InstantWechat 几乎长得一模一样，仅仅因为换了个“电视品牌（支付宝）”，
 * 程序员就被迫重新造一个全新的类！
 */
public class InstantAlipay implements LegacyPayment {
    @Override
    public String pay(String orderId, double amount) {
        // 把“即时模式”和“支付宝渠道”焊死在同一行代码里
        return "INSTANT@ALIPAY:" + orderId + "=" + amount;
    }
}
