package com.designpatterns.fromzero.behavioral.p20_state.after;

import java.util.Objects;

/**
 * 【角色自我介绍】我是“手里握着一张闯关状态卡的聪明订单”（状态上下文）。
 *
 * 生活比喻：就像路口的红绿灯箱，我里面不再塞满乱七八糟的 if-else，
 * 而是只攥着当前正亮着的那一张状态卡（OrderState）！
 * 有人想对我做“付款、发货、取消”，我都直接问手里这张卡片：“现在亮着你，能干这事吗？”
 * 因为每张状态卡都是电脑认识的正规类对象，再也不会把 "已支付" 手抖敲成 "己支付" 啦！
 */
public class OrderContext {

    // 订单手里当前正亮着的那一张状态卡
    private OrderState state;

    /** 订单一出生，手里默认握着第一关的“未支付卡（UnpaidState）”。 */
    public OrderContext() {
        // 用真正的卡片对象，不可能拼错字，也不会没发卡就上场
        this.state = new UnpaidState();
    }

    /**
     * 换下一张状态卡的专属暗门（刻意不加 public，只有同包里的正规状态卡才能调用）：
     * 就像闯关游戏只有“当前关卡过关了”才能给你发下一关的卡片，外人休想作弊强行塞卡！
     */
    void setState(OrderState nextState) {
        this.state = Objects.requireNonNull(nextState, "nextState must not be null");
    }

    public OrderState getState() {
        return state;
    }

    public String getStateName() {
        return state.name();
    }

    /** 按下“付款”按钮：全权交给当前亮着的状态卡来裁决。 */
    public void pay() {
        // 如果现在是未支付卡，就换成已支付卡；如果已经付过或取消了，卡片会直接报错拦下！
        state.pay(this);
    }

    /** 按下“发货”按钮：全权交给当前亮着的状态卡来裁决。 */
    public void ship() {
        // 如果现在还拿着未支付卡，它会当场大喊“未支付，门都没有！”立刻报错拦停！
        state.ship(this);
    }

    /** 按下“取消”按钮：同样交给当前状态卡按规矩决定能不能取消。 */
    public void cancel() {
        state.cancel(this);
    }
}
