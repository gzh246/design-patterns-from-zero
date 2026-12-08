package com.designpatterns.fromzero.katas.kata05_order_state.reference;

/**
 * 【第 5 关参考答案 · 状态卡片 1：待支付（UNPAID）】
 * 刚下完单还没掏钱时的状态卡！我只允许两件合情合理的事：
 * - 允许“支付” -> 自己帮大管家换成 PaidState（已支付卡）；
 * - 允许“取消” -> 自己帮大管家换成 CancelledState（已取消卡）。
 * 至于“没给钱就想发货”或“直接确认收货”？门儿都没有，统统抛异常挡回！
 */
public class UnpaidState implements OrderState {

    @Override
    public String name() {
        // 亮出本卡片名牌："UNPAID"（待支付）
        return "UNPAID";
    }

    @Override
    public void pay(OrderContext context) {
        // 合法流转（由卡片自己完成切换！）：顾客掏钱了，请大管家换上“已支付卡 PaidState”并记一笔流水账
        // 为什么由状态卡片自己决定下一张卡？因为只有当前卡片最清楚自己下一步能去哪儿！
        context.transitionTo(new PaidState(), "PAY -> PAID");
    }

    @Override
    public void ship(OrderContext context) {
        // 堵死白嫖发货漏洞：还没付钱绝不允许发货，直接抛 IllegalStateException 拒绝，原状态和账本纹丝不动！
        throw new IllegalStateException("未支付订单禁止发货");
    }

    @Override
    public void confirmDelivery(OrderContext context) {
        // 非法越级：钱都没付、货都没影，当然不能提前确认收货！
        throw new IllegalStateException("未支付订单禁止确认收货");
    }

    @Override
    public void cancel(OrderContext context) {
        // 合法流转：还没付钱前不想买了，痛快换成终态“已取消卡 CancelledState”
        context.transitionTo(new CancelledState(), "CANCEL -> CANCELLED");
    }
}
