package com.designpatterns.fromzero.katas.kata05_order_state.reference;

/**
 * 【第 5 关参考答案 · 状态卡片 4：已完成（COMPLETED，终点站）】
 * 恭喜交易圆满结束！我是“人生终点站”之一的终态卡片：
 * 一旦换上我，这笔订单就永久盖章归档了——不管是支付、发货、再次确认收货还是取消，
 * 全部 4 个按钮一律拉响警报拒绝，绝不让已经结案的订单被误操作改乱！
 */
public class CompletedState implements OrderState {

    @Override
    public String name() {
        // 亮出本卡片名牌："COMPLETED"（已完成终态）
        return "COMPLETED";
    }

    @Override
    public void pay(OrderContext context) {
        // 终态封口：交易早结束了，禁止支付（原状态和日志丝毫不会改动）
        throw new IllegalStateException("已完成订单不可支付");
    }

    @Override
    public void ship(OrderContext context) {
        // 终态封口：货早就签收了，禁止发货
        throw new IllegalStateException("已完成订单不可发货");
    }

    @Override
    public void confirmDelivery(OrderContext context) {
        // 终态封口：已经签收完成，防止重复点确认收货
        throw new IllegalStateException("订单已完成，请勿重复确认收货");
    }

    @Override
    public void cancel(OrderContext context) {
        // 终态封口：交易已完成，不能直接取消订单
        throw new IllegalStateException("已完成订单不可取消");
    }
}
