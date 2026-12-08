package com.designpatterns.fromzero.structural.p09_decorator.after;

/**
 * 【角色自我介绍 · 装饰器模式主角接口】嗨，我是“同一款奶茶杯”的统一接口！
 * 不管是最里层的原味奶茶（短信），还是外面套的椰果（邮件）、布丁（推送），全都实现我；
 * 所以客人眼里不管套多少层，它依然是一杯标准奶茶，照常喊 send() 就行！
 */
public interface Notifier {
    // 不管套了多少层小料，外面永远只喊这一句口令，层层通知就会自动接力发出去
    void send(String message);
}
