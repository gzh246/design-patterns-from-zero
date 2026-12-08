package com.designpatterns.fromzero.behavioral.p17_observer.after;

import java.util.List;

/**
 * 【角色自我介绍】我是听广播的“会员积分发奖员”（具体观察者之一）。
 *
 * 生活比喻：我也订阅了校园大喇叭！只要听到哪位同学买东西付了钱，
 * 我就看喜报纸条上写了多少钱，按“花 1 块钱送 1 积分（零头向下取整）”的规矩给他加上积分！
 */
public class PointsObserver implements OrderObserver {

    private final List<String> trace;

    public PointsObserver(List<String> trace) {
        this.trace = trace;
    }

    @Override
    public void onPaySuccess(OrderPaidEvent event) {
        // 抹去小数零头，按整数元发积分（比如 199.5 元发 199 积分）
        int points = (int) Math.floor(event.amount());
        trace.add("POINTS_ADDED:" + event.userId() + ":" + points);
    }
}
