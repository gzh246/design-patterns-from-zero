package com.designpatterns.fromzero.structural.p12_bridge.before;

/**
 * 【角色自我介绍 · 反面教材版（3×2=6 台焊死一体机之 6）】
 * 嗨，我是“分期付遥控器 + 支付宝电视”焊死在一起的 6 号一体机！
 * 到我这里已经写满 6 个类了——如果明天老板加 1 个银联渠道、再加 1 种刷脸支付模式，
 * 4 种模式 × 3 个渠道立刻暴涨到 12 个类！这就是可怕的“M×N 乘法类爆炸”！
 */
public class InstallmentAlipay implements LegacyPayment {
    @Override
    public String pay(String orderId, double amount) {
        // 又一次把“分成 3 期”和“支付宝渠道”硬绑在了一起
        return "INSTALLMENT(3x" + (amount / 3.0) + ")@ALIPAY:" + orderId;
    }
}
