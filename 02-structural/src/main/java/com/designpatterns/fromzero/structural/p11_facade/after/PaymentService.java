package com.designpatterns.fromzero.structural.p11_facade.after;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 【角色自我介绍 · 门面重构版 · 子系统 2】嗨，我是幕后的 2 号智能电器——“收银扣款机”！
 * 注意看：加了门面之后，我本身一行逻辑都不用大改，依然只干好“收钱盖红章”这一件分内事！
 * 门面绝不会抢我的活，它只负责在正确的时机（锁好库存之后、发货之前）按下我的开关。
 */
public class PaymentService {
    // 盖过“已付款”红章的订单名单
    private final Set<String> paidOrders = new HashSet<>();
    // 动作录像带：记下付款成功的瞬间
    private final List<String> trace;

    public PaymentService(List<String> trace) {
        this.trace = trace;
    }

    // 执行扣款：校验金额合法后盖红章、录像，并返回 "TXN-订单号" 流水凭证
    public String pay(String orderId, double amount) {
        // 金额 <= 0 绝不收款，抛出异常后门面会捕获它并自动去解锁库存！
        if (amount <= 0) {
            throw new IllegalArgumentException("支付金额必须大于 0");
        }
        paidOrders.add(orderId);
        trace.add("PAYMENT_PAID:" + orderId);
        return "TXN-" + orderId;
    }

    public boolean isPaid(String orderId) {
        return paidOrders.contains(orderId);
    }
}
