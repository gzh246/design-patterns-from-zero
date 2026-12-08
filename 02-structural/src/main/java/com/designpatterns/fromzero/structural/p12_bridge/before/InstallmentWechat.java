package com.designpatterns.fromzero.structural.p12_bridge.before;

/**
 * 【角色自我介绍 · 反面教材版（3×2=6 台焊死一体机之 5）】
 * 嗨，我是“分期付遥控器 + 微信电视”焊死在一起的 5 号一体机！
 * 看看下面这行“金额除以 3”的分期算法——因为和微信绑死了，隔壁支付宝分期类里还得再抄一遍；
 * 万一老板说要把默认 3 期改成 6 期，所有分期一体机全得翻出来逐个改，漏改一个就出大 Bug！
 */
public class InstallmentWechat implements LegacyPayment {
    @Override
    public String pay(String orderId, double amount) {
        // 把“分成 3 期”的算法和“微信渠道”死死绑在了一起
        return "INSTALLMENT(3x" + (amount / 3.0) + ")@WECHAT:" + orderId;
    }
}
