package com.designpatterns.fromzero.katas.kata05_order_state.reference;

import java.util.ArrayList;
import java.util.List;

/**
 * 【第 5 关参考答案 · 订单大管家（状态模式上下文 Context）】
 * 通关后对比一下，看看重构后的大管家变得多清爽：
 * 1. 再也不存容易拼错字的裸字符串，而是手里握着一张真正的 OrderState 状态卡片！
 * 2. 收到任何按钮指令（付钱/发货/签收/取消），大管家一行 if-else 都不用写，
 *    直接把指令转交给手里的当前卡片（currentState）做决定！
 * 3. 只有合法切换才会通过包内私密通道 transitionTo 同步换卡 + 记账，非法操作报错时原状态和账本丝毫不脏！
 */
public class OrderContext {

    // 订单号用 final 锁死，一辈子不变
    private final String orderId;
    // 大管家手里当前握着的状态卡片（刚建单时自动拿到“待支付卡 UnpaidState”）
    private OrderState currentState;
    // 用 final 锁死流水账本的引用，确保始终往同一本账本里记账
    private final List<String> transitionLog = new ArrayList<>();

    public OrderContext(String orderId) {
        // 入口检查：订单号不能为空或纯空格
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("订单号不能为空");
        }
        this.orderId = orderId;
        // 新订单诞生时的唯一合法起点：待支付状态卡
        this.currentState = new UnpaidState();
    }

    public String getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return currentState.name();
    }

    // 按下“支付”按钮：把 this（订单大管家自己）交给当前状态卡，由卡片决定报错还是换新卡！
    public void pay() {
        currentState.pay(this);
    }

    // 按下“发货”按钮：完全委托给当前状态卡表态
    public void ship() {
        currentState.ship(this);
    }

    // 按下“确认收货”按钮：完全委托给当前状态卡表态
    public void confirmDelivery() {
        currentState.confirmDelivery(this);
    }

    // 按下“取消订单”按钮：完全委托给当前状态卡表态
    public void cancel() {
        currentState.cancel(this);
    }

    public List<String> getTransitionLog() {
        return List.copyOf(transitionLog);
    }

    // 为什么这个方法故意不写 public（包级可见）？
    // 因为只允许同包下的 5 张官方状态卡片调用它来“换卡 + 记账”！
    // 外面的调用者绝不能偷偷绕过规则直接把状态跳成 COMPLETED，而且换卡与记账绑在一起，保证永远同步、不会只改一半！
    void transitionTo(OrderState nextState, String logEntry) {
        this.currentState = nextState;
        this.transitionLog.add(logEntry);
    }
}
