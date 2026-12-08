package com.designpatterns.fromzero.structural.p12_bridge.after;

/**
 * 【角色自我介绍 · 桥接模式轨道 1：电视品牌线】嗨，我是“支付渠道”独立接口！
 * 就像家里“遥控器 × 电视品牌”里的电视机统一插口：我只管从具体渠道（微信/支付宝/银联）划款，
 * 根本不用操心手里拿着的遥控器是即时付、分期付还是预授权！
 */
public interface PayChannel {
    // 报出自己这家“电视品牌”的代号，比如 "WECHAT" 或 "ALIPAY"
    String channelCode();

    // 真正动手从这个渠道扣款：给我订单号和本次扣款金额，返回扣款凭证
    String transfer(String orderId, double amount);
}
