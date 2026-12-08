package com.designpatterns.fromzero.behavioral.p15_strategy.after;

/**
 * 【角色自我介绍】我是“运费策略卡”的统一尺寸模子（策略接口）。
 *
 * 生活比喻：出门去同一个目的地，你可以坐公交、地铁或者打车，
 * 选哪种交通工具（算法）随时可换。为了能像换游戏卡带一样“拔一张、插一张”，
 * 我们先定好统一的卡片规格：每张卡都必须写明自己叫什么名字、怎么算运费。
 *
 * 清晰分工：策略卡只负责“怎么算”，各算各的互不打扰；
 * 至于“按名字挑出哪一张策略卡”，交给通讯录 ShippingStrategyRegistry 来管。
 */
public interface ShippingStrategy {

    /** 报出这张策略卡的名字（比如 "normal"），方便通讯录按名字一眼找到它。 */
    String type();

    /** 照着这张卡自己的公式算运费，里面干干净净，不需要任何 if-else 猜别人。 */
    double calc(double weightKg, double distanceKm);
}
