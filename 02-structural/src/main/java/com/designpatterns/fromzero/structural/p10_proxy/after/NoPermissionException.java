package com.designpatterns.fromzero.structural.p10_proxy.after;

/**
 * 【角色自我介绍 · 代理模式警报】嗨，我是保安拦人时拉响的“禁止入内警报”！
 * 只要没有管理员通行证的人想闯进去做敏感操作（比如删订单、封账号），
 * 门卫就会当场抛出我这个异常，把对方挡在小区铁门外面，绝不让他碰到屋里的业主！
 */
public class NoPermissionException extends RuntimeException {
    public NoPermissionException(String message) {
        super(message);
    }
}
