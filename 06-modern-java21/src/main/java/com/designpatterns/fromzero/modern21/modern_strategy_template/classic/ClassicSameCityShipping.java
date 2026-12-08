package com.designpatterns.fromzero.modern21.modern_strategy_template.classic;

/**
 * 【老写法：同城闪送运费策略类】
 * 第三间“为了一行公式盖起来的房子”。
 * 注意看：虽然它只用到了距离 distanceKm，但也必须老老实实签下同一份合同并接收两个参数，
 * 到了 ModernShippingStrategies 里，这整份文件直接浓缩成 (w, d) -> d * 3.0 几个字！
 */
public class ClassicSameCityShipping implements ClassicShippingStrategy {
    @Override
    public double calculate(double weightKg, double distanceKm) {
        // 同城闪送是骑手小哥按路程跑腿：每公里收 3 块钱，不按公斤称重
        return distanceKm * 3.0;
    }
}
