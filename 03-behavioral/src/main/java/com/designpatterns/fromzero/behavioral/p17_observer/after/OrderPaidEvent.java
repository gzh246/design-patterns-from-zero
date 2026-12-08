package com.designpatterns.fromzero.behavioral.p17_observer.after;

/**
 * 【角色自我介绍】我是校园大喇叭里要念的“喜报小纸条”（支付成功事件对象）。
 *
 * 生活比喻：订单付款成功后，把最关键的 3 条信息写在这张不可涂改的明信片上：
 * 订单号（orderId）、买东西的人（userId）、花了多少钱（amount），
 * 交给大喇叭一广播，台下每个听众拿到同一张小纸条，各自按需要干自己的活！
 * （注：Java 的 record 就是专门用来装数据的“只读小卡片”，写上去就不能乱改。）
 */
public record OrderPaidEvent(String orderId, String userId, double amount) {
}
