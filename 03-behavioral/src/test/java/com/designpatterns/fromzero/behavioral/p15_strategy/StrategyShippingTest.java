package com.designpatterns.fromzero.behavioral.p15_strategy;

import com.designpatterns.fromzero.behavioral.p15_strategy.after.ExpressShipping;
import com.designpatterns.fromzero.behavioral.p15_strategy.after.NormalShipping;
import com.designpatterns.fromzero.behavioral.p15_strategy.after.SameCityShipping;
import com.designpatterns.fromzero.behavioral.p15_strategy.after.ShippingCalculator;
import com.designpatterns.fromzero.behavioral.p15_strategy.after.ShippingStrategy;
import com.designpatterns.fromzero.behavioral.p15_strategy.after.ShippingStrategyRegistry;
import com.designpatterns.fromzero.behavioral.p15_strategy.before.MonolithicShippingCalculator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【小实验场】用两场对比实验，亲眼看看“策略模式（出门挑公交/地铁/打车）”有多灵活！
 *
 * 实验 1：试试改造前的“大杂烩计算器”，想加个“次日达”不改源码根本办不到；
 * 实验 2：试试改造后的“插卡计算器 + Map 通讯录”，随时换卡算账，还能直接登记新卡！
 */
class StrategyShippingTest {

    @Test
    void before_addingNextDayShippingFailsWithoutEditingMonolith() {
        // 第 1 步：请出改造前把所有公式焊死在一起的大杂烩计算器
        MonolithicShippingCalculator calculator = new MonolithicShippingCalculator();

        // 第 2 步：验证原本写死的 3 种快递还能正常算钱（重 2 公斤、距离 10 公里）
        // 普通快递：2 * 2 = 4 元；加急快递：2 * 2 + 15 = 19 元；同城闪送：10 * 3 = 30 元
        assertEquals(4.0, calculator.calcShippingFee("normal", 2.0, 10.0));
        assertEquals(19.0, calculator.calcShippingFee("express", 2.0, 10.0));
        assertEquals(30.0, calculator.calcShippingFee("sameCity", 2.0, 10.0));

        // 第 3 步：现在想试一种新快递 "nextDay"（次日达），不改老源码就会立刻报错失败！
        UnsupportedOperationException ex = assertThrows(
                UnsupportedOperationException.class,
                () -> calculator.calcShippingFee("nextDay", 2.0, 10.0)
        );
        // 确认报错信息里清清楚楚写着不认识 "nextDay"
        assertTrue(ex.getMessage().contains("nextDay"));
    }

    @Test
    void after_strategiesAreInterchangeableAndExtensible() {
        // 第 1 步：拿出一台插卡计算器，先插进“普通快递”卡片（就像出门先选坐公交）
        ShippingCalculator calculator = new ShippingCalculator(new NormalShipping());

        // 第 2 步：同一个计算器，随时拔旧卡、插新卡，算账方式立刻跟着变！
        // 插着普通卡：2 * 2 = 4 元
        assertEquals(4.0, calculator.calc(2.0, 10.0));

        // 换成加急卡（改打出租车）：2 * 2 + 15 = 19 元
        calculator.setStrategy(new ExpressShipping());
        assertEquals(19.0, calculator.calc(2.0, 10.0));

        // 换成同城闪送卡（改坐地铁）：10 * 3 = 30 元
        calculator.setStrategy(new SameCityShipping());
        assertEquals(30.0, calculator.calc(2.0, 10.0));

        // 第 3 步：考验扩展力！请出“策略通讯录”，当场现做一张全新的“次日达”卡片登记进去
        // 注意看：老代码一行都没改，只是把新卡片放进了通讯录！
        ShippingStrategyRegistry registry = new ShippingStrategyRegistry();
        registry.register(new ShippingStrategy() {
            @Override
            public String type() {
                // 给新卡片起名字叫 "nextDay"
                return "nextDay";
            }

            @Override
            public double calc(double weightKg, double distanceKm) {
                // 次日达公式：每公斤 3.5 元 + 8 元基础费
                return weightKg * 3.5 + 8.0;
            }
        });

        // 第 4 步：按名字查通讯录算钱：2 * 3.5 + 8 = 15 元，新策略马上生效！
        assertEquals(15.0, registry.calcByType("nextDay", 2.0, 10.0));
    }
}
