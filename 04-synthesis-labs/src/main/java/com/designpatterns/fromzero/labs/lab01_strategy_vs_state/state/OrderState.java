package com.designpatterns.fromzero.labs.lab01_strategy_vs_state.state;

/**
 * 【角色自我介绍】订单“闯关卡片”的统一规矩（状态接口）
 *
 * 把“状态模式”想象成通关打怪的闯关游戏：
 * - 订单的每一个阶段（未支付 → 已支付 → 已发货 → 已完成）都是一张闯关卡片；
 * - 每张卡片自己知道“这一关能做什么、不能做什么”，还认识“过关后下一张卡片是谁”；
 * - 只要玩家做对了这一关该做的事，卡片自己就会把订单送到下一关，不用外面的人操心。
 */
public interface OrderState {

    // 报出当前闯到哪一关了（比如 UNPAID、PAID）
    String name();

    // 在当前这一关按下“付款”按钮会发生什么（放行过关，还是当场拦下？）
    void pay(OrderContext order);

    // 在当前这一关按下“发货”按钮会发生什么
    void ship(OrderContext order);

    // 在当前这一关按下“确认收货”按钮会发生什么
    void confirmReceipt(OrderContext order);
}
