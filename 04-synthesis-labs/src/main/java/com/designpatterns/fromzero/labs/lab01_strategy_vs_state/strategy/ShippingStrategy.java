package com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy;

/**
 * 【角色自我介绍】运费计算方案的“统一规则牌”（策略接口）
 *
 * 把“策略模式”想象成出门挑交通工具（普通快递、加急快递、同城闪送）：
 * - 大家干的是同一件事——算出这趟快递要花多少钱；
 * - 到底选哪一种，全由外面的人自己决定，随时可以换；
 * - 每一种交通工具互相都不认识，算完钱也不会自己偷偷变成下一种。
 */
public interface ShippingStrategy {

    // 报出自己的名字（比如普通、加急、同城），方便别人认出当前挑了谁
    String name();

    // 按包裹重量（公斤）和路程（公里）算出这一趟的运费
    double calculate(double weightKg, double distanceKm);
}
