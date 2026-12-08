package com.designpatterns.fromzero.structural.p12_bridge.after;

import java.util.Locale;

/**
 * 【角色自我介绍 · 桥接重构版】嗨，我是“微信牌电视机”——微信支付渠道！
 * 我只专心住在“渠道轨道”这一侧，干干净净地负责通过微信把钱转走；
 * 至于顾客是想一次性全款付、分 3 期付，还是先预授权再扣款，随便配哪个遥控器（Payment 子类）都能遥控我！
 */
public class WechatChannel implements PayChannel {
    @Override
    public String channelCode() {
        return "WECHAT";
    }

    @Override
    public String transfer(String orderId, double amount) {
        // 拼出微信转账凭证返回给上层付款方式
        return "WECHAT_TRANSFER(" + orderId + ", " + String.format(Locale.ROOT, "%.2f", amount) + ")";
    }
}
