package com.designpatterns.fromzero.labs.lab01_strategy_vs_state.state;

/**
 * 【角色自我介绍】第 2 关卡片：“已支付”（PAID）
 *
 * 订单已经交完钱，正等仓库打包发出。这一关唯一能干的事就是“发货”：
 * 发货后由这张卡片亲手把订单送到第 3 关“已发货”；再付款或提前收货都会被拦下。
 */
public class PaidState implements OrderState {

    @Override
    public String name() {
        // 报上关卡名：我现在在第 2 关“已支付”
        return "PAID";
    }

    @Override
    public void pay(OrderContext order) {
        // 已经交过一次钱了，防止手滑付两遍，直接挡回去
        throw new IllegalStateException("订单已支付，请勿重复付款");
    }

    @Override
    public void ship(OrderContext order) {
        // 过关啦！记下“已支付 -> 已发货”，并亲手把订单送到下一关 ShippedState
        order.recordTransition("PAID -> SHIPPED");
        order.transitionTo(new ShippedState());
    }

    @Override
    public void confirmReceipt(OrderContext order) {
        // 快递小哥都还没出门呢，不能抢先点收货，当场拦住
        throw new IllegalStateException("订单尚未发货，不能确认收货");
    }
}
