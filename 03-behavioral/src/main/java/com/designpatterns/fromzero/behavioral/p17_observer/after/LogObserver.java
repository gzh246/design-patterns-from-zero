package com.designpatterns.fromzero.behavioral.p17_observer.after;

import java.util.List;

/**
 * 【角色自我介绍】我是听广播的“小黑板记录员”（具体观察者之一）。
 *
 * 生活比喻：我平时啥业务也不干，就拿着小本本站在大喇叭下面听消息，
 * 每有一笔订单付款成功，我就记上一行日志方便以后查账；不想记了随时退订走人！
 */
public class LogObserver implements OrderObserver {

    private final List<String> trace;

    public LogObserver(List<String> trace) {
        this.trace = trace;
    }

    @Override
    public void onPaySuccess(OrderPaidEvent event) {
        // 听到付款喜报，把订单号老老实实写进日志里
        trace.add("LOG_RECORDED:" + event.orderId());
    }
}
