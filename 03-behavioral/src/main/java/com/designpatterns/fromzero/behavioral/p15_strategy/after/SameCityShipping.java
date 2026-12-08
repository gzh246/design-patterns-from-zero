package com.designpatterns.fromzero.behavioral.p15_strategy.after;

/**
 * 【角色自我介绍】我是“同城闪送”策略卡（具体策略之一）。
 *
 * 生活比喻：就像在城里坐“地铁/骑手专送”——不管书包多重，主要按路程远近计费。
 * 以后如果同城闪送涨价了，只改我这一张小卡片就行，绝不会波及普通快递和加急快递。
 */
public class SameCityShipping implements ShippingStrategy {

    @Override
    public String type() {
        return "sameCity";
    }

    @Override
    public double calc(double weightKg, double distanceKm) {
        // 同城闪送只看路程远近：每公里收 3 元（不按重量收费）
        return distanceKm * 3.0;
    }
}
