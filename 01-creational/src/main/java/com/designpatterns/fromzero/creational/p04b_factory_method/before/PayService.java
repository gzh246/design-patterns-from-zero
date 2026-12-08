package com.designpatterns.fromzero.creational.p04b_factory_method.before;

/**
 * 【角色介绍·统一收银合同（反例包）】支付服务接口（PayService）。
 *
 * 只要签了这份最简合同的收银员，就保证会做一件事：按指定金额收钱（pay）。
 * 本反例重点演示：就算产品已经统一接口了，如果只靠“僵硬的简单工厂”来派人，扩展新渠道依然会被卡死！
 */
public interface PayService {
    // 唯一上岗技能：收款并返回一张收款小票
    String pay(double amount);
}
