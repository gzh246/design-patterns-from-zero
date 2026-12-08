package com.designpatterns.fromzero.structural.p12_bridge.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是旧支付系统里“把遥控器和电视焊死在一起”的老式一体机接口！
 * 没用桥接模式时，老板把“怎么付（遥控器：即时/分期/预授权）”和“用哪家付（电视品牌：微信/支付宝）”
 * 全混在同一个接口底下生子类——结果只要两头各自扩展，子类数量立刻按乘法（M×N）疯狂爆炸！
 */
public interface LegacyPayment {
    // 统一付钱入口：传入订单号和金额，返回一串模拟支付凭证
    String pay(String orderId, double amount);
}
