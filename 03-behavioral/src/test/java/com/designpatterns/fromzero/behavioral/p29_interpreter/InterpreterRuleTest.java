package com.designpatterns.fromzero.behavioral.p29_interpreter;

import com.designpatterns.fromzero.behavioral.p29_interpreter.after.Expression;
import com.designpatterns.fromzero.behavioral.p29_interpreter.after.RuleContext;
import com.designpatterns.fromzero.behavioral.p29_interpreter.after.RuleParser;
import com.designpatterns.fromzero.behavioral.p29_interpreter.before.NaiveRuleEvaluator;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【角色自我介绍：解释器模式（算术小树 / 积木拼句）的“考官测试间”】
 *
 * 这个测试类安排了两场规则算分大比拼：
 * 1. 第 1 场（Before 反例）：让拿 String.split 硬切的旧算分器去算带括号规则，亲眼看它卡壳崩溃；
 * 2. 第 2 场（After 正例）：请搭积木老师傅 RuleParser 把带一层甚至两层括号的规则搭成积木小树，
 *       拿不同年龄、VIP、消费额的顾客资料卡轮流测试，验证每一个答案都丝毫不差！
 */
class InterpreterRuleTest {

    /** 测试用的典型嵌套括号规则：先算括号里的「成年或者 VIP」，再要求「消费满 1000」。 */
    private static final String NESTED_RULE = "(age > 18 OR vip == true) AND spend >= 1000";

    /**
     * 实验 1（旧版大菜刀切字符串翻车现场）：没括号勉强行，一有括号立刻把 "(age" 当字段名报错。
     */
    @Test
    void before_naiveStringSplitFailsOnNestedParentheses() {
        // ① 准备场景：造一个拿 String.split 硬切的旧算分器，和一位 25 岁、非 VIP、消费 1200 的顾客
        NaiveRuleEvaluator evaluator = new NaiveRuleEvaluator();
        Map<String, Object> user = Map.of("age", 25, "vip", false, "spend", 1200);

        // ② 触发操作 & ③ 断言验证：
        //    遇到没有括号的平直句子能勉强算对 true；
        assertTrue(evaluator.evaluate("age > 18 AND spend >= 1000", user));

        //    但只要一加上括号，split 就把左括号和 age 粘成了 "(age"，当场崩溃抛异常！
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> evaluator.evaluate(NESTED_RULE, user)
        );
        // 确认报错信息里清清楚楚写着那个被切坏的 "(age"
        assertTrue(ex.getMessage().contains("(age"));
    }

    /**
     * 实验 2（积木小树算分）：验证一层括号、多层嵌套括号与 AND/OR 优先级全都精准无误。
     */
    @Test
    void after_astExpressionEvaluatesNestedParenthesesAccurately() {
        // ① 准备场景：请搭积木老师傅把带括号的规则句子拼成一棵会自己算答案的积木小树
        RuleParser parser = new RuleParser();
        Expression rule = parser.parse(NESTED_RULE);

        // ② 逐位考考 4 种典型顾客资料卡，检验括号里的 OR 和外面的 AND 配合得严丝合缝：
        //    顾客 1：25 岁成年（非 VIP）且消费 1200 → 左括号内成立 且 右边满 1000 → true
        assertTrue(rule.interpret(new RuleContext(Map.of("age", 25, "vip", false, "spend", 1200))));

        //    顾客 2：16 岁未成年但是 VIP，消费正好 1000 → 靠括号里 OR 放行 且 右边满 1000 → true
        assertTrue(rule.interpret(new RuleContext(Map.of("age", 16, "vip", true, "spend", 1000))));

        //    顾客 3：25 岁又是 VIP，但消费只有 999 → 左边成立却被外层 AND 拦下 → false
        assertFalse(rule.interpret(new RuleContext(Map.of("age", 25, "vip", true, "spend", 999))));

        //    顾客 4：既未成年又不是 VIP，哪怕消费 2000 → 括号里就不成立，AND 直接短路判 false
        assertFalse(rule.interpret(new RuleContext(Map.of("age", 16, "vip", false, "spend", 2000))));

        // ③ 加码升级考试（两层嵌套括号）：((age >= 20 AND spend >= 500) OR (vip == true AND newUser == true))
        Expression complexRule = parser.parse("((age >= 20 AND spend >= 500) OR (vip == true AND newUser == true))");
        //    左半边不成立，但右半边同时满足“是 VIP 且是新用户” → OR 树枝放行返回 true
        assertTrue(complexRule.interpret(new RuleContext(Map.of("age", 17, "spend", 100, "vip", true, "newUser", true))));
        //    左半边不成立，右半边虽是 VIP 却不是新用户 → 两边全不成立，返回 false
        assertFalse(complexRule.interpret(new RuleContext(Map.of("age", 17, "spend", 100, "vip", true, "newUser", false))));
    }
}
