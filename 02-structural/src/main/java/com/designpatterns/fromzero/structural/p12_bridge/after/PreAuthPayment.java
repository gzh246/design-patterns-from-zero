package com.designpatterns.fromzero.structural.p12_bridge.after;

import java.util.List;
import java.util.Locale;

/**
 * 【角色自我介绍 · 桥接重构版】嗨，我是“住酒店先冻押金再结账遥控器”——预授权支付模式！
 * 我的付款节奏固定分两步：先冻结额度（FREEZE），再确认扣款（CAPTURE）。
 * 有了桥接模式后，这两步流程全项目只需在我这里写一遍，就能同时遥控微信、支付宝和未来所有新渠道！
 */
public class PreAuthPayment extends Payment {
    public PreAuthPayment(PayChannel channel) {
        super(channel);
    }

    @Override
    public List<String> pay(String orderId, double amount) {
        // 模式轨道只专注“先冻住、再扣走”的两步舞步；具体找哪家银行/平台干活，全听桥对面 channel 的安排！
        return List.of(
                // 第 1 步：问清桥对面渠道的名号（channelCode），记下冻结押金动作
                "PRE_AUTH_FREEZE[" + channel.channelCode() + "]:" + orderId + "=" + String.format(Locale.ROOT, "%.2f", amount),
                // 第 2 步：顺着桥调用 channel.transfer 真正把钱核销划走
                "PRE_AUTH_CAPTURE:" + channel.transfer(orderId, amount)
        );
    }
}
