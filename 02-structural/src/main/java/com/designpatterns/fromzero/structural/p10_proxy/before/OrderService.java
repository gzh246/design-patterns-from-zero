package com.designpatterns.fromzero.structural.p10_proxy.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是小区里“订单业主”家门口贴着的服务清单（接口）！
 * 我规定了外面的人来找订单服务时，能办两件事：删掉一笔订单，或者问问某笔订单还在不在。
 */
public interface OrderService {
    // 敏感大动作：把指定编号的订单彻底删掉（没门卫拦着的话，谁都能乱删！）
    void deleteOrder(String orderId);

    // 普通只读查询：问一句“这个订单还在账本里吗？”
    boolean containsOrder(String orderId);
}
