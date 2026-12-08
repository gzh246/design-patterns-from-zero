package com.designpatterns.fromzero.modern21.modern_strategy_template.classic;

/**
 * 【老写法：普通快递运费策略类】
 * 核心逻辑其实只有一行小学生乘法：重量 × 2 元。
 * 但在传统策略模式里，为了这一行小公式，我们不得不专门“盖一间房子”（新建一个独立 .java 文件）！
 * 对比 modern.ModernShippingStrategies 里的一句 (w, d) -> w * 2.0，感受一下有多啰嗦。
 */
public class ClassicNormalShipping implements ClassicShippingStrategy {
    @Override
    public double calculate(double weightKg, double distanceKm) {
        // 普通快递只看包裹有多重：每公斤收 2 块钱，距离再远也不额外加价
        return weightKg * 2.0;
    }
}
