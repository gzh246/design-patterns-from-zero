package com.designpatterns.fromzero.labs.lab01_strategy_vs_state.state;

/**
 * 【角色自我介绍】终点站卡片：“已完成”（COMPLETED）
 *
 * 恭喜全部通关！这张卡片后面再也没有下一关了，
 * 就像游戏通关后的结算画面，不管是付款、发货还是再次签收，一律温柔拒绝。
 */
public class CompletedState implements OrderState {

    @Override
    public String name() {
        // 报上关卡名：我已经到达终点“已完成”
        return "COMPLETED";
    }

    @Override
    public void pay(OrderContext order) {
        // 通关结束了，不能再付钱
        throw new IllegalStateException("已完成订单不可支付");
    }

    @Override
    public void ship(OrderContext order) {
        // 通关结束了，不能再发货
        throw new IllegalStateException("已完成订单不可发货");
    }

    @Override
    public void confirmReceipt(OrderContext order) {
        // 已经签收过了，不能反复点确认收货
        throw new IllegalStateException("订单已完成，请勿重复签收");
    }
}
