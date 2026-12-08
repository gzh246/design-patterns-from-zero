package com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy;

/**
 * 【角色自我介绍】同城闪送计费方案（就像叫小哥骑电动车同城直送）
 *
 * 它只管按路程算同城运费，不认识其他快递方案，也不会在算完后自己切换到别的方案，
 * 全听外面的人什么时候挑它上场。
 */
public class SameCityShipping implements ShippingStrategy {
    @Override
    public String name() {
        // 报上名字：我是“同城闪送”
        return "SAME_CITY";
    }

    @Override
    public double calculate(double weightKg, double distanceKm) {
        // 同城闪送按公里算：每公里 3 块钱，但如果算出来不到 8 块，就按最低起步价 8 块收
        return Math.max(8.0, distanceKm * 3.0);
    }
}
