package com.designpatterns.fromzero.creational.p04a_simple_factory.after;

/**
 * 【角色介绍·统一收银合同（重构后）】支付服务接口（PayService）。
 *
 * 工厂造出来的每一位收银员都签了这张合同，所以业务柜台根本不用管对方背后是支付宝还是微信，
 * 只要认准这张 PayService 合同，闭着眼睛喊 pay / refund / channelName 就能干活！
 */
public interface PayService {
    // 技能 1：向客人收钱，返回支付小票
    String pay(double amount);

    // 技能 2：给客人退钱，返回退款小票
    String refund(double amount);

    // 技能 3：报出自己的支付渠道名字
    String channelName();
}
