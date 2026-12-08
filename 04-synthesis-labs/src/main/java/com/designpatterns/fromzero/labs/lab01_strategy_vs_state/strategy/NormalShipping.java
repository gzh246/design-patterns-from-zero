package com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy;

/**
 * 【角色自我介绍】普通快递计费方案（就像出门慢慢走路或坐公交车）
 *
 * 它只专心算“普通快递多少钱”，根本不知道世上还有“加急”或“同城”，
 * 算完也不会自己变成别的快递——这就是策略模式里“各干各的、互不认识”。
 */
public class NormalShipping implements ShippingStrategy {
    @Override
    public String name() {
        // 报上名字：我是“普通快递”
        return "NORMAL";
    }

    @Override
    public double calculate(double weightKg, double distanceKm) {
        // 普通快递按重量算：每公斤 2 块钱，不管路有多远
        return weightKg * 2.0;
    }
}
