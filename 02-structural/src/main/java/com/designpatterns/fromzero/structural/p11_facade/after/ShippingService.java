package com.designpatterns.fromzero.structural.p11_facade.after;

import java.util.List;

/**
 * 【角色自我介绍 · 门面重构版 · 子系统 3】嗨，我是幕后的 3 号智能电器——“快递打包发货机”！
 * 虽然有了门面按钮替我保证“先付款、再发货”，但我自己心里的防线（isPaid 校验）依然一动不动——
 * 万一有人绕开门面直接按我开关，我照样能守住“不付钱绝不发货”的底线！
 */
public class ShippingService {
    // 连着收银机，发货前必须先看“已付款”红章
    private final PaymentService paymentService;
    // 动作录像带：记下创建物流单的时间点
    private final List<String> trace;

    public ShippingService(PaymentService paymentService, List<String> trace) {
        this.paymentService = paymentService;
        this.trace = trace;
    }

    // 查验已付款后建物流单，返回 "SHIP-订单号"
    public String createShipment(String orderId, String address) {
        // 哪怕外面有门面把关，子系统自己该守的业务底线也不能撤掉
        if (!paymentService.isPaid(orderId)) {
            throw new IllegalStateException("订单尚未支付，禁止创建物流单: " + orderId);
        }
        trace.add("SHIPPING_CREATED:" + orderId);
        return "SHIP-" + orderId;
    }
}
