package com.designpatterns.fromzero.creational.p04b_factory_method.after;

/**
 * 【角色介绍·统一收银合同（重构后）】支付服务接口（PayService）。
 *
 * 不管是哪间专属车间造出来的收银员，只要签了这份合同，
 * 总调度台 PaymentDispatcher 就能一视同仁地喊它收钱和报渠道名！
 */
public interface PayService {
    // 技能 1：替客人完成收款并返回小票
    String pay(double amount);

    // 技能 2：报出自己代表的渠道名
    String channelName();
}
