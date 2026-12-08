package com.designpatterns.fromzero.behavioral.p15_strategy.after;

import java.util.Objects;

/**
 * 【角色自我介绍】我是“插卡式运费计算器”！
 * 我手里只留着一个标准卡槽（ShippingStrategy），压根不认识普通快递、加急快递这些具体类。
 * 外面随时调用 setStrategy 换卡，就像你出门自己决定坐公交还是打车（卡片自己不会擅自跳变）。
 */
public class ShippingCalculator {

    private ShippingStrategy strategy;

    public ShippingCalculator(ShippingStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy must not be null");
    }

    /** 随时换卡：不用拆开计算器改代码，拔掉旧卡、插上新策略卡就能换算法。 */
    public void setStrategy(ShippingStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy must not be null");
    }

    /** 按下“开始算钱”按钮，把重量和距离交给卡槽里当前那张卡去算。 */
    public double calc(double weightKg, double distanceKm) {
        // 干干净净一行搞定：这里完全没有 if-else，插着哪张卡就用哪张卡的公式！
        return strategy.calc(weightKg, distanceKm);
    }
}
