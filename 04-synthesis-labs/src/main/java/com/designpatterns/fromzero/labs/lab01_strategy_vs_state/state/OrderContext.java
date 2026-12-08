package com.designpatterns.fromzero.labs.lab01_strategy_vs_state.state;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 【角色自我介绍】订单本人（状态模式里的“正在闯关的小主角”）
 *
 * 状态模式最大的特点，一句话就能记住：下一关去哪，由手里的闯关卡片自己决定！
 * 就像玩通关打怪：你一出生就在第 1 关“未支付”，付完钱卡片自己把你送到第 2 关“已支付”，
 * 根本不许外面的人随便作弊跳关。
 *
 * 对比旁边策略模式的 ShippingCalculator：
 * 1. 外面的人不能自己塞一张状态卡片进来，只能按下“付款/发货/收货”这几个按钮；
 * 2. 新订单天生从第 1 关 UnpaidState 起步，一步一步按顺序闯关；
 * 3. 换关的方法 transitionTo(OrderState) 故意不加 public，防止外面的人偷偷作弊改关卡。
 */
public class OrderContext {

    // 订单编号，相当于小主角的名字牌
    private final String orderId;
    // 订单手里当前拿着的那张“闯关卡片”
    private OrderState state;
    // 闯关日记本：把每一次“从哪一关走到哪一关”都记下来，方便回头检查
    private final List<String> transitionLog = new ArrayList<>();

    public OrderContext(String orderId) {
        this.orderId = orderId;
        // 关键区别：新订单一出生就固定站在第 1 关“未支付”，不能让外面随便挑起点
        this.state = new UnpaidState();
    }

    public String getOrderId() {
        return orderId;
    }

    public String currentStateName() {
        // 问问手里的闯关卡片：现在正停在哪一关？
        return state.name();
    }

    // 刻意不写 public（只给同包里的闯关卡片用）：只有卡片自己能帮订单换到下一关，杜绝外面乱跳级
    void transitionTo(OrderState nextState) {
        this.state = nextState;
    }

    // 往闯关日记本里记下一笔“从旧关卡 -> 新关卡”的脚印
    void recordTransition(String log) {
        transitionLog.add(log);
    }

    public List<String> getTransitionLog() {
        return Collections.unmodifiableList(transitionLog);
    }

    public void pay() {
        // 关键区别：把订单自己（this）交给当前卡片——卡片决定“放行并送到下一关”还是“当场拦住报错”
        state.pay(this);
    }

    public void ship() {
        // 同样交给当前卡片去判断：现在能发货吗？
        state.ship(this);
    }

    public void confirmReceipt() {
        // 同样交给当前卡片去判断：现在能点确认收货吗？
        state.confirmReceipt(this);
    }
}
