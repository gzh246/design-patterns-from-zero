package com.designpatterns.fromzero.structural.p12_bridge.after;

import java.util.List;
import java.util.Objects;

/**
 * 【角色自我介绍 · 桥接模式轨道 2：遥控器线 & 那座“桥”所在地！】
 * 嗨，我是所有“付款遥控器”的总模板！
 * 把“支付模式”和“支付渠道”拆成两条独立轨道，全靠下面那行 protected final PayChannel channel 架起一座桥连起来：
 * 从此新加渠道只 +1 个类、新加模式只 +1 个类，类数量从乘法（M×N）降维成加法（M+N）！
 */
public abstract class Payment {
    // ★★★ 整篇桥接模式最核心的一行代码：这就是连接“遥控器（模式）”与“电视（渠道）”的那座桥！★★★
    // 因为写成接口 PayChannel，而不是写死成 WechatChannel，所以任何遥控器都能配任何品牌的电视！
    protected final PayChannel channel;

    // 造遥控器时，必须把要配对的“电视渠道”传进来连上桥；如果传了 null（没连电视），当场报错拦住
    protected Payment(PayChannel channel) {
        this.channel = Objects.requireNonNull(channel, "channel must not be null");
    }

    // 每款遥控器按键节奏不一样（有的按一下全款付，有的按三下分期付），交给各自子类决定怎么走桥调 channel
    public abstract List<String> pay(String orderId, double amount);
}
