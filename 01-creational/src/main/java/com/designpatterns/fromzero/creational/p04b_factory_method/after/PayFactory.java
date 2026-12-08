package com.designpatterns.fromzero.creational.p04b_factory_method.after;

/**
 * 【角色介绍·专属车间统一加盟合同（工厂方法核心）】支付工厂接口（PayFactory）。
 *
 * 用生活来打比方：
 * 以前是 1 间大杂烩车间管所有渠道，挤得要命；现在改成“一种支付方式，单开一间专属小车间”！
 * 只要签了这份加盟合同，每间小车间只需回答两个问题：
 * 1. 你负责哪个招牌名字？（payType()）
 * 2. 请现造一位你自家的收银员给我！（create()）
 *
 * 注意看：create() 连参数都不用传了，因为支付宝车间永远只造支付宝，彻底消灭 if-else！
 */
public interface PayFactory {
    // 亮出本车间的招牌名（如 "alipay"），供前台总调度台登记花名册
    String payType();

    // 工厂方法本体：专心造出本车间负责的那一种收银员，绝不操心别的渠道
    PayService create();
}
