package com.designpatterns.fromzero.labs.lab01_strategy_vs_state.state;

/**
 * 【角色自我介绍】第 3 关卡片：“已发货”（SHIPPED）
 *
 * 包裹已经在快递车上往买家家里飞奔啦！这一关只等买家点“确认收货”，
 * 点完就由这张卡片把订单送到终点站“已完成”；回头付钱或重复发货统统不许。
 */
public class ShippedState implements OrderState {

    @Override
    public String name() {
        // 报上关卡名：我现在在第 3 关“已发货”
        return "SHIPPED";
    }

    @Override
    public void pay(OrderContext order) {
        // 货都已经发走了，不可能再付一次钱，直接拦下
        throw new IllegalStateException("已发货订单不能再次支付");
    }

    @Override
    public void ship(OrderContext order) {
        // 包裹已经寄出去了，不能再发一遍，拦下防止寄双份
        throw new IllegalStateException("订单已发货，请勿重复发货");
    }

    @Override
    public void confirmReceipt(OrderContext order) {
        // 过关啦！买家签收完毕，记下脚印并把订单送到终点站 CompletedState
        order.recordTransition("SHIPPED -> COMPLETED");
        order.transitionTo(new CompletedState());
    }
}
