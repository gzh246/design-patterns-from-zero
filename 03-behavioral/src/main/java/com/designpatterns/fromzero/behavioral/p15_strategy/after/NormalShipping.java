package com.designpatterns.fromzero.behavioral.p15_strategy.after;

/**
 * 【角色自我介绍】我是“普通快递”策略卡（具体策略之一）。
 *
 * 生活比喻：就像出门选坐“普通公交车”——价格最实惠，不急着赶时间。
 * 我只专心管好普通快递这一种算法，其他快递怎么涨价、怎么算钱跟我一点关系都没有。
 */
public class NormalShipping implements ShippingStrategy {

    @Override
    public String type() {
        return "normal";
    }

    @Override
    public double calc(double weightKg, double distanceKm) {
        // 普通快递只看包裹多重：每公斤固定收 2 元（不用管距离多远）
        return weightKg * 2.0;
    }
}
