package com.designpatterns.fromzero.labs.lab01_strategy_vs_state.state;

/**
 * 【角色自我介绍】第 1 关卡片：“未支付”（UNPAID）
 *
 * 刚下单时订单就站在这里。这一关只认一件事——“付钱”！
 * 付了钱，这张卡片就会亲手把你送到第 2 关“已支付”；
 * 要是没付钱就想发货或收货，它立刻吹哨拦下！
 */
public class UnpaidState implements OrderState {

    @Override
    public String name() {
        // 报上关卡名：我现在在第 1 关“未支付”
        return "UNPAID";
    }

    @Override
    public void pay(OrderContext order) {
        // 过关啦！先在日记本记下脚印，再由这张卡片亲手把订单送到下一关 PaidState
        order.recordTransition("UNPAID -> PAID");
        order.transitionTo(new PaidState());
    }

    @Override
    public void ship(OrderContext order) {
        // 还没给钱就想发货？直接亮红牌拒绝！不用外面到处写 if-else 去猜状态
        throw new IllegalStateException("未支付订单禁止发货");
    }

    @Override
    public void confirmReceipt(OrderContext order) {
        // 钱都没付、货也没发，当然不能点确认收货，立刻拦下
        throw new IllegalStateException("未支付订单不能确认收货");
    }
}
