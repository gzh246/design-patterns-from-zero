package com.designpatterns.fromzero.labs;

import com.designpatterns.fromzero.labs.lab04_overengineering.overengineered.OverengineeredConfigService;
import com.designpatterns.fromzero.labs.lab04_overengineering.simple.SimpleConfigParser;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 【Lab 04 手把手对照实验】一间小木屋（30 行、1 个类） vs 杀鸡用牛刀博物馆（绕五道弯、9 间房子）！
 *
 * 这一课是全书最清醒的防坑课：学了那么多设计模式，可千万别为了“炫技”硬往简单代码上堆！
 * 下面把朴素版和过度设计版并排跑一遍，你会亲眼看到：
 * 两边算出来的答案一字不差完全一样，但右边多出来的 8 个文件和 5 层跳转纯属自找麻烦！
 * 记住终极检验口诀：把这些花哨架子删掉之后，如果代码变得更清楚好懂，那它就是过度设计！
 */
class Lab04OverengineeringTest {

    @Test
    void simpleAndOverengineeredProduceIdenticalResultsForFixedTwoFormats() {
        // 准备两份超简单的测试配置：一份 JSON，一份 XML，都只含 timeout=3000 和 retry=2
        String json = "{\"timeout\":\"3000\",\"retry\":\"2\"}";
        String xml = "<config>\n  <timeout>3000</timeout>\n  <retry>2</retry>\n</config>";

        // 请出两位选手同台比武：
        // 左边：SimpleConfigParser（1 间小木屋，从上到下 30 秒看完）
        SimpleConfigParser simple = new SimpleConfigParser();
        // 右边：OverengineeredConfigService（背后藏着策略+工厂+单例+建造者+装饰器整整 9 间房子！）
        OverengineeredConfigService overengineered = new OverengineeredConfigService();

        // 第一回合比 JSON：两边拆出来的 Map 完完全全一模一样，多盖的 8 间房子白费力气！
        Map<String, String> simpleJson = simple.parse("JSON", json);
        Map<String, String> overJson = overengineered.parseConfig("JSON", json);
        assertEquals(Map.of("timeout", "3000", "retry", "2"), simpleJson);
        assertEquals(simpleJson, overJson);

        // 第二回合比 XML：两边结果还是 100% 相同——真正厉害的高手，懂得在不需要模式时勇敢不用模式！
        Map<String, String> simpleXml = simple.parse("XML", xml);
        Map<String, String> overXml = overengineered.parseConfig("XML", xml);
        assertEquals(Map.of("timeout", "3000", "retry", "2"), simpleXml);
        assertEquals(simpleXml, overXml);
    }
}
