package com.designpatterns.fromzero.behavioral.p17_observer.after;

import java.util.List;

/**
 * 【角色自我介绍】我是听广播的“短信通知邮递员”（具体观察者之一）。
 *
 * 生活比喻：我戴着“听众证”守在广播站下面，只要大喇叭播报哪笔订单付完钱了，
 * 我就照着纸条上的订单号和顾客名字，立刻发一条“购买成功”的短信给顾客！
 */
public class NotifyObserver implements OrderObserver {

    private final List<String> trace;

    public NotifyObserver(List<String> trace) {
        this.trace = trace;
    }

    @Override
    public void onPaySuccess(OrderPaidEvent event) {
        // 从喜报里取出订单号和顾客 ID，发短信并登记到记录本
        trace.add("NOTIFICATION_SENT:" + event.orderId() + "->" + event.userId());
    }
}
