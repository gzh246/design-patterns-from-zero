package com.designpatterns.fromzero.katas.kata05_order_state.reference;

/**
 * 【第 5 关参考答案 · 状态卡片 3：已发货（SHIPPED）】
 * 包裹已经在快递车上飞奔啦！这时候规则超简单，只认“确认收货”这一个合法出口：
 * - 允许“确认收货” -> 顾客拆箱签收，换上 CompletedState（已完成终态卡）；
 * - 禁止再付钱、再发一次货，也**严禁直接取消**（东西都上路了，不能点一下就取消白拿货！）。
 */
public class ShippedState implements OrderState {

    @Override
    public String name() {
        // 亮出本卡片名牌："SHIPPED"（已发货）
        return "SHIPPED";
    }

    @Override
    public void pay(OrderContext context) {
        // 货都在快递车上了，当然不能再重复支付，抛异常拒绝
        throw new IllegalStateException("已发货订单不可重复支付");
    }

    @Override
    public void ship(OrderContext context) {
        // 防止仓库发重两份包裹：已经发过货就拒绝再次发货
        throw new IllegalStateException("订单已发货，请勿重复发货");
    }

    @Override
    public void confirmDelivery(OrderContext context) {
        // 本卡片唯一合法出口：顾客收到快递点签收，由卡片自己帮大管家换上“已完成终态卡 CompletedState”！
        context.transitionTo(new CompletedState(), "CONFIRM -> COMPLETED");
    }

    @Override
    public void cancel(OrderContext context) {
        // 堵死“发货后乱取消”的漏洞：快递已经发走，想退货必须走售后流程，这里坚决拒绝直接取消！
        throw new IllegalStateException("已发货订单不可直接取消");
    }
}
