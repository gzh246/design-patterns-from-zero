package com.designpatterns.fromzero.katas.kata05_order_state.reference;

/**
 * 【第 5 关参考答案 · 订单状态卡片“统一模板”（接口）】
 * 为什么用状态模式能彻底消灭漏判？
 * 想象每一种订单阶段都是一张游戏状态卡（待支付卡、已支付卡、已发货卡、已完成卡、已取消卡）：
 * 这份接口强迫**每一张卡片**都必须亲口回答：“在我这张卡生效时，遇到支付、发货、确认收货、取消这 4 个按钮，
 * 到底该换上哪张新卡片，还是直接报错拒绝？”
 * Java 编译器会亲自帮你监督，少实现一个按钮都编译不过，再也漏不掉任何边界！
 */
public interface OrderState {

    /** 亮出这张状态卡片的大名（例如 "UNPAID"、"PAID"、"SHIPPED"、"COMPLETED"、"CANCELLED"） */
    String name();

    /** 当前状态下收到“支付”按钮指令时怎么办 */
    void pay(OrderContext context);

    /** 当前状态下收到“发货”按钮指令时怎么办 */
    void ship(OrderContext context);

    /** 当前状态下收到“确认收货”按钮指令时怎么办 */
    void confirmDelivery(OrderContext context);

    /** 当前状态下收到“取消订单”按钮指令时怎么办 */
    void cancel(OrderContext context);
}
