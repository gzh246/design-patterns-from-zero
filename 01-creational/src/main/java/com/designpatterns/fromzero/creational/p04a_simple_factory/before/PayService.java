package com.designpatterns.fromzero.creational.p04a_simple_factory.before;

/**
 * 【角色介绍·统一收银合同（反例包）】支付服务接口（PayService）。
 *
 * 什么是 interface（接口）？它就像超市给所有收银员定好的“上岗合同”：
 * 不管你是支付宝、微信、银联还是数字人民币，只要签了这份合同，
 * 就必须学会做下面这 3 件一模一样的事：收钱、退钱、报出自己的名字！
 */
public interface PayService {
    // 技能 1：帮客人收款，返回一张写着“哪个渠道收了多少钱”的小票
    String pay(double amount);

    // 技能 2：帮客人原路退钱，返回退款小票
    String refund(double amount);

    // 技能 3：大声报出自己代表的支付渠道名字（比如 "alipay"），方便对账和查状态
    String channelName();
}
