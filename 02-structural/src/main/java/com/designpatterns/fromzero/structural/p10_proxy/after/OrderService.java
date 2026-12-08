package com.designpatterns.fromzero.structural.p10_proxy.after;

/**
 * 【角色自我介绍 · 代理模式核心接口】嗨，我是“订单大门”的统一业务规范！
 * 屋里的真业主（OrderServiceImpl）和门口的保安（代理）都实现我同一个接口——
 * 这样访客照常喊 deleteOrder，先由门卫接住把关，合格了再转交给屋里业主！
 */
public interface OrderService {
    // 敏感写操作：删订单（必须先过门卫安检 + 登记访客本！）
    void deleteOrder(String orderId);

    // 普通只读查询：问订单还在不在（不影响数据安全，门卫可以直接放行）
    boolean containsOrder(String orderId);
}
