package com.designpatterns.fromzero.behavioral.p17_observer.after;

import java.util.List;
import java.util.Objects;

/**
 * 【角色自我介绍】我是改造后“轻轻松松的订单小朋友”（事件发布者）。
 *
 * 生活比喻：以前付完钱我得自己跑断腿通知四五个部门；现在我只要把自己的状态改成“已支付”，
 * 然后对着校园大喇叭（OrderEventBus）喊一声“我付款成功啦！”，剩下的事谁关心谁自己来听！
 * 看一看我的文件顶部：连一个库存、积分、短信类的名字都没出现过，彻底松绑！
 */
public class Order {

    // 订单的基础身份信息：订单号、下单人、金额
    private final String orderId;
    private final String userId;
    private final double amount;
    // 手里只握着一个“校园大喇叭”，不直接联系任何下游部门
    private final OrderEventBus eventBus;
    // 记录这笔订单有没有付完钱，刚建单时是 false（未支付）
    private boolean paid = false;

    public Order(String orderId, String userId, double amount, OrderEventBus eventBus) {
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.eventBus = Objects.requireNonNull(eventBus, "eventBus must not be null");
    }

    /** 顾客付完钱了：先给自己盖上“已支付”印章，再往大喇叭里塞一张喜报小纸条！ */
    public void paySuccess() {
        this.paid = true;
        // 最关键的一行：只管对着大喇叭广播喜报，台下有几个人听、听完干什么，我完全不管！
        eventBus.publishPaySuccess(new OrderPaidEvent(orderId, userId, amount));
    }

    public boolean isPaid() {
        return paid;
    }

    /** 把订单的关键信息整理成一张小清单返回，方便查看。 */
    public List<String> summary() {
        return List.of(orderId, userId, String.valueOf(amount), String.valueOf(paid));
    }
}
