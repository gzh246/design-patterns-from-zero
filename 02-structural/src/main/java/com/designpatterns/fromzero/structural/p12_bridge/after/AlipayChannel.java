package com.designpatterns.fromzero.structural.p12_bridge.after;

import java.util.Locale;

/**
 * 【角色自我介绍 · 桥接重构版】嗨，我是“支付宝牌电视机”——支付宝支付渠道！
 * 和微信渠道一样，我彻底跟“支付模式”解绑了：以后哪怕老板新发明 10 种花式付款模式，
 * 我这台“支付宝电视”一行代码都不用改，直接就能被所有新遥控器顺着“桥”连接使用！
 */
public class AlipayChannel implements PayChannel {
    @Override
    public String channelCode() {
        return "ALIPAY";
    }

    @Override
    public String transfer(String orderId, double amount) {
        // 拼出支付宝扣款凭证返回给上层付款方式
        return "ALIPAY_TRANSFER(" + orderId + ", " + String.format(Locale.ROOT, "%.2f", amount) + ")";
    }
}
