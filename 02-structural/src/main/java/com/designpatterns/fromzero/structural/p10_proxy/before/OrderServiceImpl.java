package com.designpatterns.fromzero.structural.p10_proxy.before;

import java.util.HashSet;
import java.util.Set;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是住在“没装大门也没配保安”小区里的老实业主（真身对象）！
 * 谁敲门喊一句 deleteOrder，我连来人是谁都不问、访客本也不记，闭着眼睛就把重要订单给删了——
 * 这在真实系统里就是一场安全灾难：路人甲都能乱删数据，事后查监控连是谁干的都不知道！
 */
public class OrderServiceImpl implements OrderService {
    private final Set<String> orders = new HashSet<>();

    public OrderServiceImpl(Set<String> initialOrders) {
        this.orders.addAll(initialOrders);
    }

    @Override
    public void deleteOrder(String orderId) {
        // 事故现场：既不查通行证（是不是管理员），也不登记访客本（审计日志），直接把订单撕了！
        orders.remove(orderId);
    }

    @Override
    public boolean containsOrder(String orderId) {
        return orders.contains(orderId);
    }
}
