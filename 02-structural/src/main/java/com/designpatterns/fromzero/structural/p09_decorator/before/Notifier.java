package com.designpatterns.fromzero.structural.p09_decorator.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是“通知奶茶杯”的统一杯型标准！
 * 就像奶茶店里不管你点什么口味，最后递给客人的都是一杯能插吸管喝的奶茶（Notifier），
 * 咱公司规定：所有发消息的工具，都必须会听懂 send(消息内容) 这句口令。
 */
public interface Notifier {
    // 统一的发消息口令：把要通知的内容交给它，它负责发给用户
    void send(String message);
}
