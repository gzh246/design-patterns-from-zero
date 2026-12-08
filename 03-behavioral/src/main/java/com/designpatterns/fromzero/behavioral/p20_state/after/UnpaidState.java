package com.designpatterns.fromzero.behavioral.p20_state.after;

/**
 * 【角色自我介绍】我是第一关的“未支付状态卡”（具体状态卡之一）。
 *
 * 生活比喻：就像红绿灯亮着红灯——规矩明明白白写在我这张卡上：
 * - 想发货？门都没有！没付钱怎么能拿货，当场报错拦停！
 * - 愿意付钱？太好了，帮你换成下一张“已支付卡（PaidState）”！
 * - 不想买了要取消？没问题，换成“已取消卡（CancelledState）”结束这一局！
 */
public class UnpaidState implements OrderState {

    @Override
    public String name() {
        return "UNPAID";
    }

    @Override
    public void pay(OrderContext order) {
        // 过关换卡！直接换成正规的 PaidState 卡片，编译器盯着名字，彻底消灭 "已支付/己支付" 错别字！
        order.setState(new PaidState());
    }

    @Override
    public void ship(OrderContext order) {
        // 严格守规矩：还在未支付这一关就想发货？门都没有，直接抛异常拦停！
        throw new IllegalStateException("订单未支付，禁止发货");
    }

    @Override
    public void cancel(OrderContext order) {
        // 还没付钱时取消订单是允许的：换上“已取消卡”结束流程
        order.setState(new CancelledState());
    }
}
