package com.designpatterns.fromzero.structural.p12_bridge.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是电器商场里快要崩溃的“一体机配货员”！
 * 顾客报出“想要的遥控器模式（mode）+ 电视品牌（channel）”，我只能去仓库里把提前焊死的 6 台一体机挨个对号找出来；
 * 只要顾客想要的新组合（比如“即时+银联”或“刷脸+微信”）还没提前焊成一体机，我就只能原地举手投降报错！
 */
public class LegacyPaymentRouter {
    // 根据顾客报的“模式 + 渠道”，从 6 个提前写死的交叉子类里翻出对应一体机
    public LegacyPayment resolve(String mode, String channel) {
        // 把“支付模式”和“支付渠道”拼成一把查找钥匙，比如 "INSTANT:ALIPAY"
        String key = mode + ":" + channel;
        // 事故现场：只能靠 switch 穷举 3×2 = 6 个提前焊死的一体机子类
        return switch (key) {
            // 即时付款 × 支付宝 / 微信
            case "INSTANT:ALIPAY" -> new InstantAlipay();
            case "INSTANT:WECHAT" -> new InstantWechat();
            // 分期付款 × 支付宝 / 微信
            case "INSTALLMENT:ALIPAY" -> new InstallmentAlipay();
            case "INSTALLMENT:WECHAT" -> new InstallmentWechat();
            // 预授权付款 × 支付宝 / 微信
            case "PRE_AUTH:ALIPAY" -> new PreAuthAlipay();
            case "PRE_AUTH:WECHAT" -> new PreAuthWechat();
            // 只要任何一条轨道加了新成员（比如银联或刷脸），没补齐整排交叉子类就会当场卡死报错！
            default -> throw new UnsupportedOperationException(
                    "M×N 继承类爆炸：缺少交叉组合子类 -> " + key);
        };
    }
}
