package com.designpatterns.fromzero.structural.p10_proxy.after;

import java.util.HashSet;
import java.util.Set;

/**
 * 【角色自我介绍 · 代理模式真身】嗨，我是住在小区里面的“订单真身业主”！
 * 有了门口的保安（代理）帮我查通行证、写访客登记本之后，我只要专心管好订单增删查，业务干干净净！
 */
public class OrderServiceImpl implements OrderService {
    private final Set<String> orders = new HashSet<>();

    public OrderServiceImpl(Set<String> initialOrders) {
        this.orders.addAll(initialOrders);
    }

    @Override
    public void deleteOrder(String orderId) {
        // 能走到这里的，都已经通过门口保安查证放行，直接执行真正的删单
        orders.remove(orderId);
    }

    @Override
    public boolean containsOrder(String orderId) {
        return orders.contains(orderId);
    }
}
