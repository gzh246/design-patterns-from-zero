package com.designpatterns.fromzero.behavioral.p15_strategy.after;

import java.util.HashMap;
import java.util.Map;

/**
 * 【角色自我介绍】我是“策略卡通讯录”（策略 + Map 注册表的黄金搭档）。
 *
 * 生活比喻：出门有公交、地铁、打车三种方式，策略卡只管“怎么算钱”，
 * 而我就像一本贴着标签的通讯录（Map）：你告诉我想要的名字（如 "express"），
 * 我一秒翻到对应的那张策略卡递给你，再也不用写一长串 if / else if 去挨个猜！
 *
 * 为什么少不了我？因为如果光把算钱公式拆成卡片，外面挑卡时还在写 if-else，
 * 以后新增“次日达”时照样得去改老代码；有了通讯录，只要把新卡登记进来就行！
 */
public class ShippingStrategyRegistry {

    // 通讯录小本本：左边记名字（如 "normal"），右边存对应的策略卡对象
    private final Map<String, ShippingStrategy> strategies = new HashMap<>();

    /** 开张时先把默认自带的 3 张常用快递卡登记进通讯录。 */
    public ShippingStrategyRegistry() {
        register(new NormalShipping());
        register(new ExpressShipping());
        register(new SameCityShipping());
    }

    /**
     * 登记新卡窗口：以后想加“次日达”“冷链”等新配送方式，
     * 只要做一张新卡片调用这个方法放进通讯录，旧代码一行都不用动！
     */
    public void register(ShippingStrategy strategy) {
        // 用卡片自己报的名字当门牌号，把这张卡存进通讯录
        strategies.put(strategy.type(), strategy);
    }

    /** 按名字查通讯录：直接翻出对应的策略卡；如果查无此卡，马上大声报错提醒。 */
    public ShippingStrategy resolve(String type) {
        ShippingStrategy strategy = strategies.get(type);
        if (strategy == null) {
            // 没登记过的配送类型绝不瞎猜，第一时间抛出异常告诉调用者
            throw new IllegalArgumentException("Unknown shipping type: " + type);
        }
        return strategy;
    }

    /** 一条龙省心服务：先从通讯录挑出对应策略卡，再插进计算器直接把运费算出来。 */
    public double calcByType(String type, double weightKg, double distanceKm) {
        return new ShippingCalculator(resolve(type)).calc(weightKg, distanceKm);
    }
}
