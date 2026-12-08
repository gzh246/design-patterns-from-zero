package com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy;

/**
 * 【角色自我介绍】加急快递计费方案（就像赶时间直接打出租车）
 *
 * 它只专心算“加急快递多少钱”，和普通快递、同城闪送互不相识，
 * 外面的人想省时间时才会主动把它换上来。
 */
public class ExpressShipping implements ShippingStrategy {
    @Override
    public String name() {
        // 报上名字：我是“加急快递”
        return "EXPRESS";
    }

    @Override
    public double calculate(double weightKg, double distanceKm) {
        // 加急快递在每公斤 2 块钱的基础上，多收 15 块钱“跑腿加急费”
        return weightKg * 2.0 + 15.0;
    }
}
