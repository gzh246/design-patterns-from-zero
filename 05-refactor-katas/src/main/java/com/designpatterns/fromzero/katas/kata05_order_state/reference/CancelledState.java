package com.designpatterns.fromzero.katas.kata05_order_state.reference;

/**
 * 【第 5 关参考答案 · 状态卡片 5：已取消（CANCELLED，终点站）】
 * 我是另一张“永久盖章作废”的终态卡片！
 * 还记得练手场里已取消的订单点一下 pay() 居然又起死回生变成已支付的闹剧吗？
 * 换上我这张卡片后，4 个按钮全部铁面无私地抛 IllegalStateException，彻底杜绝“死单复活”！
 */
public class CancelledState implements OrderState {

    @Override
    public String name() {
        // 亮出本卡片名牌："CANCELLED"（已取消终态）
        return "CANCELLED";
    }

    @Override
    public void pay(OrderContext context) {
        // 堵死“死单复活”漏洞：订单已经作废，严禁再次扣款支付，也不允许改动状态！
        throw new IllegalStateException("已取消订单不可支付");
    }

    @Override
    public void ship(OrderContext context) {
        // 终态封口：作废订单绝不发货
        throw new IllegalStateException("已取消订单不可发货");
    }

    @Override
    public void confirmDelivery(OrderContext context) {
        // 终态封口：作废订单绝不能确认收货
        throw new IllegalStateException("已取消订单不可确认收货");
    }

    @Override
    public void cancel(OrderContext context) {
        // 终态封口：已经取消过了，提示别再重复点取消
        throw new IllegalStateException("订单已取消，请勿重复取消");
    }
}
