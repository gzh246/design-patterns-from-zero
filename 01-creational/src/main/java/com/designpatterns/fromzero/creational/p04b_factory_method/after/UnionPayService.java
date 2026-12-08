package com.designpatterns.fromzero.creational.p04b_factory_method.after;

/**
 * 【角色介绍·银联收银员（重构后）】由 UnionPayFactory 专属车间造出来的员工。
 *
 * 签了 PayService 统一收银合同，专门负责银联刷卡收款。
 */
public class UnionPayService implements PayService {
    // 按合同实现银联收款并返回小票
    @Override
    public String pay(double amount) {
        return "UNIONPAY:" + amount;
    }

    // 按合同报出自己的工牌名 "unionpay"
    @Override
    public String channelName() {
        return "unionpay";
    }
}
