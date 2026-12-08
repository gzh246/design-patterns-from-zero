package com.designpatterns.fromzero.behavioral.p15_strategy.after;

/**
 * 【角色自我介绍】我是“加急特快”策略卡（具体策略之一）。
 *
 * 生活比喻：就像赶时间时选“打出租车”——速度飞快，但要多付一笔起步加急费。
 * 我把自己独立的算钱公式装在卡片里，随时可以插进计算器替换别的快递方式。
 */
public class ExpressShipping implements ShippingStrategy {

    @Override
    public String type() {
        return "express";
    }

    @Override
    public double calc(double weightKg, double distanceKm) {
        // 加急快递公式：基础按每公斤 2 元算，再多加 15 元加急费
        return weightKg * 2.0 + 15.0;
    }
}
