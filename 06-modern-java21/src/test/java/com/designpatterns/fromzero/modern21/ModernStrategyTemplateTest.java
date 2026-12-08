package com.designpatterns.fromzero.modern21;

import com.designpatterns.fromzero.modern21.modern_strategy_template.boundary.ColdChainShippingStrategy;
import com.designpatterns.fromzero.modern21.modern_strategy_template.boundary.GiantLambdaIncident;
import com.designpatterns.fromzero.modern21.modern_strategy_template.classic.ClassicAlipayOrderFlow;
import com.designpatterns.fromzero.modern21.modern_strategy_template.classic.ClassicExpressShipping;
import com.designpatterns.fromzero.modern21.modern_strategy_template.classic.ClassicNormalShipping;
import com.designpatterns.fromzero.modern21.modern_strategy_template.classic.ClassicSameCityShipping;
import com.designpatterns.fromzero.modern21.modern_strategy_template.classic.ClassicWechatOrderFlow;
import com.designpatterns.fromzero.modern21.modern_strategy_template.modern.ModernOrderFlow;
import com.designpatterns.fromzero.modern21.modern_strategy_template.modern.ModernShippingStrategies;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【教学对照测试 2：Lambda 轻量化策略 & 模板方法 + 巨型 Lambda 踩坑红线】
 * 三场对比小实验，带你一次看清“什么时候用 Lambda 最香、什么时候必须退回独立类”：
 * 1. 简单运费公式：Map + BiFunction 小机器 vs 传统 4 个策略类；
 * 2. 简单下单流程：Consumer 小工人回调 vs 抽象父类 + 2 个支付子类；
 * 3. 复杂冷链事故：亲眼看看“一锅粥 Lambda”和“独立策略类”半夜报错时的堆栈长什么样！
 */
class ModernStrategyTemplateTest {

    @Test
    void modernStrategy_matchesClassicAlgorithmsWithoutBoilerplateClasses() {
        // 实验 1（策略模式大瘦身）：请出装满 BiFunction + Lambda 小机器的新式运费计算器
        // 下面拿同一个“3 公斤、10 公里”的包裹，让新式小机器和传统 3 个独立策略类同台比试算账！
        ModernShippingStrategies modern = new ModernShippingStrategies();

        // 比试 A（普通快递）：每公斤 2 元 -> 3 × 2 = 6 元，结果分毫不差
        assertEquals(new ClassicNormalShipping().calculate(3.0, 10.0), modern.calculate("normal", 3.0, 10.0), 0.001);
        // 比试 B（特快专递）：每公斤 2 元 + 15 元加急费 -> 21 元，不用单独建房子也算得一模一样
        assertEquals(new ClassicExpressShipping().calculate(3.0, 10.0), modern.calculate("express", 3.0, 10.0), 0.001);
        // 比试 C（同城闪送）：每公里 3 元 -> 10 × 3 = 30 元，Map 查表 + Lambda 同样分毫不差
        assertEquals(new ClassicSameCityShipping().calculate(3.0, 10.0), modern.calculate("sameCity", 3.0, 10.0), 0.001);
    }

    @Test
    void modernTemplateFlow_replacesInheritanceTreeWithCompositionConsumer() {
        // 实验 2（模板方法大瘦身）：请出新式下单流水线——不用继承、不用生子类，
        // 只要把“具体怎么付钱”写成一张 Lambda 小纸条，交给吃进记录本干活的 Consumer 小工人！
        ModernOrderFlow flow = new ModernOrderFlow();

        // 场次 A（支付宝）：老办法得专门 new 一个 ClassicAlipayOrderFlow 子类；
        // 新办法把 c -> c.add("PAY_ALIPAY:" + c.orderId()) 当参数传进去，跑出来的三步轨迹完全一致
        List<String> classicAlipay = new ClassicAlipayOrderFlow().execute("ORD-1");
        List<String> modernAlipay = flow.executeOrderFlow("ORD-1", c -> c.add("PAY_ALIPAY:" + c.orderId()));
        assertEquals(classicAlipay, modernAlipay);

        // 场次 B（微信支付）：再换一张微信支付 Lambda 小纸条，同样零继承、零子类，步骤轨迹一模一样
        List<String> classicWechat = new ClassicWechatOrderFlow().execute("ORD-2");
        List<String> modernWechat = flow.executeOrderFlow("ORD-2", c -> c.add("PAY_WECHAT:" + c.orderId()));
        assertEquals(classicWechat, modernWechat);
    }

    @Test
    void boundary_giantLambdaExposesOpaqueStackFrameWhileNamedStrategyIsClear() {
        // 实验 3（抓现行！Lambda 不是万能药）：
        // 故意制造一张“零下 20 度深冷，却忘放保温箱”的违规冷链订单，让两套代码当场炸锅，比一比谁的报错更清楚！
        GiantLambdaIncident.ColdChainOrder invalidOrder =
                new GiantLambdaIncident.ColdChainOrder("ORD-COLD", 2.0, 10.0, -20.0, false);

        // 现场 A（反例：把几十行业务搅成一锅粥的巨型 Lambda）：
        // 接住它抛出的异常，把报错堆栈一行行翻出来看，果然出现了让人抓瞎的黑盒名字 lambda$...
        GiantLambdaIncident incident = new GiantLambdaIncident();
        IllegalStateException lambdaEx = assertThrows(IllegalStateException.class,
                () -> incident.process("coldChain", invalidOrder));
        // 验证堆栈里确实混进了匿名 lambda$... 帧——半夜排查线上事故时根本看不清是哪一步炸了
        boolean hasOpaqueLambdaFrame = Arrays.stream(lambdaEx.getStackTrace())
                .anyMatch(frame -> frame.getMethodName().startsWith("lambda$"));
        assertTrue(hasOpaqueLambdaFrame);

        // 现场 B（正例：乖乖退回独立具名策略类 ColdChainShippingStrategy）：
        // 同样接住异常再看堆栈，这次像高清导航一样，直接指明炸在 applyTemperatureSurcharge 温控方法里！
        ColdChainShippingStrategy named = new ColdChainShippingStrategy();
        IllegalStateException namedEx = assertThrows(IllegalStateException.class,
                () -> named.calculate(invalidOrder));
        // 验证堆栈里清清楚楚印着类名 ColdChainShippingStrategy 和方法名 applyTemperatureSurcharge
        boolean hasClearNamedFrame = Arrays.stream(namedEx.getStackTrace())
                .anyMatch(frame -> frame.getClassName().endsWith("ColdChainShippingStrategy")
                        && frame.getMethodName().equals("applyTemperatureSurcharge"));
        assertTrue(hasClearNamedFrame);

        // 尾声（验证正常订单等价）：换一张“乖乖配好保温箱”的合法深冷订单，证明两种写法算出的正常运费完全一致
        GiantLambdaIncident.ColdChainOrder validOrder =
                new GiantLambdaIncident.ColdChainOrder("ORD-COLD-OK", 2.0, 10.0, -20.0, true);
        assertEquals(incident.process("coldChain", validOrder), named.calculate(validOrder), 0.001);
    }
}
