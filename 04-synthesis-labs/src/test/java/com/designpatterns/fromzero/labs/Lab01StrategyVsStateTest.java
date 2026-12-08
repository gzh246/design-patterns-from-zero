package com.designpatterns.fromzero.labs;

import com.designpatterns.fromzero.labs.lab01_strategy_vs_state.state.OrderContext;
import com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy.ExpressShipping;
import com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy.NormalShipping;
import com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy.SameCityShipping;
import com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy.ShippingCalculator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 【Lab 01 手把手对照实验】策略模式 vs 状态模式：代码长得像双胞胎，玩法却完全相反！
 *
 * 用两个生活画面，10 秒记住它们真正的区别：
 * 1. 上半场（策略模式 = 出门换交通工具）：选公交、打车还是闪送，全由外面的人亲手挑，它们彼此不认识；
 * 2. 下半场（状态模式 = 游戏通关打怪）：外面的人只管按“付款/发货/收货”，过完一关由卡片自己把你送到下一关，
 *       想跳关作弊还会当场被拦住！
 */
class Lab01StrategyVsStateTest {

    @Test
    void strategy_callerExplicitlySelectsAndSwapsAlgorithm() {
        // 第 1 步：造一个运费计算器，由我们亲手塞进去“普通快递”方案（每公斤 2 元，3 公斤 = 6 元）
        ShippingCalculator calculator = new ShippingCalculator(new NormalShipping());
        assertEquals("NORMAL", calculator.getStrategy().name());
        assertEquals(6.0, calculator.calculateFee(3.0, 10.0), 0.001);

        // 第 2 步：想换快一点？普通快递可不会自己变成加急快递，必须由我们主动调用 setStrategy 换车！
        // 加急方案 = 3 公斤 * 2 + 15 元加急费 = 21 元
        calculator.setStrategy(new ExpressShipping());
        assertEquals("EXPRESS", calculator.getStrategy().name());
        assertEquals(21.0, calculator.calculateFee(3.0, 10.0), 0.001);

        // 第 3 步：随时可以再换成“同城闪送”（10 公里 * 3 = 30 元），想先选谁、后选谁完全自由，没有先后顺序限制
        calculator.setStrategy(new SameCityShipping());
        assertEquals("SAME_CITY", calculator.getStrategy().name());
        assertEquals(30.0, calculator.calculateFee(3.0, 10.0), 0.001);
    }

    @Test
    void state_transitionsAutomaticallyInsideLifecycleAndBlocksInvalidActions() {
        // 第 1 步：新建一笔订单，注意括号里根本没传状态卡片——订单天生自己站在第 1 关 UNPAID（未支付）
        OrderContext order = new OrderContext("ORD-2101");
        assertEquals("UNPAID", order.currentStateName());

        // 第 2 步：试着跳关作弊！还没付钱就想直接发货，第 1 关卡片立刻吹哨抛异常把你拦下
        assertThrows(IllegalStateException.class, order::ship);

        // 第 3 步：老老实实付钱！我们只喊了一声 order.pay()，卡片自己把订单送到了第 2 关 PAID（已支付）
        order.pay();
        assertEquals("PAID", order.currentStateName());

        // 第 4 步：手滑再点一次付钱？第 2 关卡片立刻拦住，防止你重复交钱
        assertThrows(IllegalStateException.class, order::pay);

        // 第 5 步：继续正常闯关——先发货（自动到第 3 关 SHIPPED），再点确认收货（自动到终点 COMPLETED）
        order.ship();
        assertEquals("SHIPPED", order.currentStateName());

        order.confirmReceipt();
        assertEquals("COMPLETED", order.currentStateName());

        // 第 6 步：翻开订单的闯关日记本核对：每一步都老老实实按顺序走完，一步也没跳过
        assertEquals(
                List.of("UNPAID -> PAID", "PAID -> SHIPPED", "SHIPPED -> COMPLETED"),
                order.getTransitionLog()
        );
    }
}
