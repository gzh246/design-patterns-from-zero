package com.designpatterns.fromzero.structural.p12_bridge.after;

import java.util.List;

/**
 * 【角色自我介绍 · 桥接重构版】嗨，我是“一键全款遥控器”——即时支付模式！
 * 我只操心“按一次就把全款扣走”这种付款节奏；至于背后到底从微信、支付宝还是银联扣，
 * 我只要顺着父类架好的桥（channel）喊一声 transfer(...)，管它是哪家电视全都能播！
 */
public class InstantPayment extends Payment {
    public InstantPayment(PayChannel channel) {
        super(channel);
    }

    @Override
    public List<String> pay(String orderId, double amount) {
        // 即时支付只需一步：顺着桥 channel 一次性划走全款，并贴上 "INSTANT:" 标签交回执行清单
        return List.of("INSTANT:" + channel.transfer(orderId, amount));
    }
}
