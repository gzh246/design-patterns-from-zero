package com.designpatterns.fromzero.structural.p11_facade.before;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 【角色自我介绍 · 反面教材版 · 子系统 2】嗨，我是智能家居里的 2 号电器——“收银扣款机”！
 * 我的任务很简单：把客人的钱收进来，给订单盖上“已付款”红章（存进 paidOrders），
 * 再吐出一张支付流水号。后面的快递机（ShippingService）必须先来我这查红章才敢发货！
 */
public class PaymentService {
    // 已经收过钱的订单红章本：只有记在这里的订单才算真正付过钱
    private final Set<String> paidOrders = new HashSet<>();
    // 动作录像带：记录什么时候完成了付款
    private final List<String> trace;

    public PaymentService(List<String> trace) {
        this.trace = trace;
    }

    // 刷卡扣款：返回 "TXN-订单号" 作为银行流水凭证
    public String pay(String orderId, double amount) {
        // 防呆安检：0 元或负数的金额肯定是填错了，直接拒收报错
        if (amount <= 0) {
            throw new IllegalArgumentException("支付金额必须大于 0");
        }
        // 给订单盖上“已付款”红章，录像带记一笔，然后返回交易流水号
        paidOrders.add(orderId);
        trace.add("PAYMENT_PAID:" + orderId);
        return "TXN-" + orderId;
    }

    public boolean isPaid(String orderId) {
        return paidOrders.contains(orderId);
    }
}
