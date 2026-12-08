package com.designpatterns.fromzero.structural.p12_bridge.before;

/**
 * 【角色自我介绍 · 反面教材版（3×2=6 台焊死一体机之 3）】
 * 嗨，我是“预授权遥控器 + 微信电视”焊死在一起的 3 号一体机！
 * 所谓预授权，就像住酒店先刷一笔押金冻住再结账——因为没把遥控器和电视拆开，
 * 我们只好又为“预授权 × 微信”专门单写了一个笨重子类！
 */
public class PreAuthWechat implements LegacyPayment {
    @Override
    public String pay(String orderId, double amount) {
        // 把“预授权模式”和“微信渠道”硬绑定在一起返回结果
        return "PRE_AUTH@WECHAT:" + orderId + "=" + amount;
    }
}
