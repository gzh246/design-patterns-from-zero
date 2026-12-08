package com.designpatterns.fromzero.behavioral.p20_state.after;

/**
 * 【角色自我介绍】我是第二关的“已支付状态卡”（具体状态卡之一）。
 *
 * 生活比喻：恭喜付完钱拿到我这张绿灯卡！我身上的规矩也很清楚：
 * 允许仓库发货换成“已发货卡（ShippedState）”，也允许发货前反悔取消换成“已取消卡”；
 * 但想再付一次钱？绝对不行，防止糊涂扣两次款！
 */
public class PaidState implements OrderState {

    @Override
    public String name() {
        return "PAID";
    }

    @Override
    public void pay(OrderContext order) {
        // 保护顾客钱包：已经拿着已支付卡了，绝不允许再重复付一遍钱！
        throw new IllegalStateException("订单已支付，请勿重复支付");
    }

    @Override
    public void ship(OrderContext order) {
        // 绿灯放行！只有付过钱的订单，才能顺利换成下一张“已发货卡”
        order.setState(new ShippedState());
    }

    @Override
    public void cancel(OrderContext order) {
        // 只要货还没发出去，顾客临时反悔允许取消退款，换成“已取消卡”
        order.setState(new CancelledState());
    }
}
