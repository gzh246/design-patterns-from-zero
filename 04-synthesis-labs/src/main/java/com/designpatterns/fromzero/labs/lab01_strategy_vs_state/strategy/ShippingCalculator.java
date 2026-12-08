package com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy;

import java.util.Objects;

/**
 * 【角色自我介绍】运费计算器（策略模式里的“挑交通工具的人”）
 *
 * 策略模式最大的特点，一句话就能记住：换谁上场，外面的人说了算！
 * 就像你今天出门：想坐公交就选普通快递，想打车就换加急快递，随时随地想换就换。
 *
 * 对比旁边状态模式的 OrderContext：
 * 1. 一开始用哪种快递，必须由外面的人亲手塞进来；
 * 2. 几种快递彼此互不认识，没有“必须先普通、再加急”的先后规矩；
 * 3. 算完运费后，计算器不会自己偷偷换成另一种快递。
 */
public class ShippingCalculator {

    // 手里当前挑中的那张“快递计费方案卡”
    private ShippingStrategy strategy;

    public ShippingCalculator(ShippingStrategy strategy) {
        // 刚造出计算器时，由外面的人亲手选第一张方案卡（不许交白卷）
        this.strategy = Objects.requireNonNull(strategy, "strategy must not be null");
    }

    public void setStrategy(ShippingStrategy strategy) {
        // 随时换交通工具的入口：外面的人想换哪个快递，直接塞进来就能立刻生效
        this.strategy = Objects.requireNonNull(strategy, "strategy must not be null");
    }

    public ShippingStrategy getStrategy() {
        return strategy;
    }

    public double calculateFee(double weightKg, double distanceKm) {
        // 先检查数字合不合理：包裹重量不能是 0 或负数，距离也不能是负数
        if (weightKg <= 0 || distanceKm < 0) {
            throw new IllegalArgumentException("weightKg must be > 0 and distanceKm >= 0");
        }
        // 把算钱的活交给手里这张方案卡；注意没有把计算器自己传进去，方案卡改不了计算器的选择
        return strategy.calculate(weightKg, distanceKm);
    }
}
