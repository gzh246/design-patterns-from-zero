package com.designpatterns.fromzero.katas.kata05_order_state.reference;

/**
 * 【第 5 关参考答案 · 状态卡片 2：已支付（PAID）】
 * 顾客已经付完钱、正等仓库打包发货的状态卡！在我手里：
 * - 允许“发货” -> 仓库寄出快递，换成 ShippedState（已发货卡）；
 * - 允许“取消” -> 趁仓库还没发货赶紧退款取消，换成 CancelledState（已取消卡）；
 * - 禁止“重复支付”（别坑顾客扣两次钱！）和“未发货就确认收货”。
 */
public class PaidState implements OrderState {

    @Override
    public String name() {
        // 亮出本卡片名牌："PAID"（已支付）
        return "PAID";
    }

    @Override
    public void pay(OrderContext context) {
        // 防止重复扣款：钱已经收过了，再按支付必须立刻抛 IllegalStateException 拦住
        throw new IllegalStateException("订单已支付，请勿重复支付");
    }

    @Override
    public void ship(OrderContext context) {
        // 全系统唯一允许发货的合法出口！由已支付卡亲自帮大管家换上“已发货卡 ShippedState”并记录流水
        context.transitionTo(new ShippedState(), "SHIP -> SHIPPED");
    }

    @Override
    public void confirmDelivery(OrderContext context) {
        // 仓库还没把包裹发出去呢，绝不能跳过发货直接点“确认收货”
        throw new IllegalStateException("订单尚未发货，禁止确认收货");
    }

    @Override
    public void cancel(OrderContext context) {
        // 趁还没发出快递，允许顾客反悔取消订单，自己切到终态“已取消卡 CancelledState”
        context.transitionTo(new CancelledState(), "CANCEL -> CANCELLED");
    }
}
