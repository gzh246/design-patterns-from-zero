package com.designpatterns.fromzero.modern21.modern_strategy_template.classic;

/**
 * 【老写法：传统运费策略的“统一岗位合同”】
 * 在没有 Lambda 的年代，哪怕只是想写三个一行算术公式（普通、特快、同城），
 * 也得先专门画一张接口合同，规定每个运费小工人必须按 (重量, 距离) -> 运费 的格式算账。
 * 对比旁边 modern.ModernShippingStrategies：Java 8 直接自带现成的
 * BiFunction<Double, Double, Double>，连这张合同文件都省掉了！
 */
public interface ClassicShippingStrategy {
    // 合同上唯一的一条规定：递给你包裹重量（公斤）和路程距离（公里），还我一个算好的运费数字
    double calculate(double weightKg, double distanceKm);
}
