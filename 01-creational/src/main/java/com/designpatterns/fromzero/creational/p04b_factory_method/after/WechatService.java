package com.designpatterns.fromzero.creational.p04b_factory_method.after;

/**
 * 【角色介绍·微信收银员（重构后）】由 WechatFactory 专属车间造出来的员工。
 *
 * 签了 PayService 统一收银合同，专门负责微信通道收款。
 */
public class WechatService implements PayService {
    // 按合同实现微信收款并返回小票
    @Override
    public String pay(double amount) {
        return "WECHAT:" + amount;
    }

    // 按合同报出自己的工牌名 "wechat"
    @Override
    public String channelName() {
        return "wechat";
    }
}
