package com.designpatterns.fromzero.behavioral.p29_interpreter.after;

import java.util.Objects;

/**
 * 【角色自我介绍：最底下的“比大小的小叶子”】
 * 我是规则树最末端的叶子，不再往下分叉，只回答一个简单问题：「查哪个字段（如 age）」+「怎么比（如 >）」+「标准值（如 18）」。
 * 算答案时直接去顾客资料卡（RuleContext）翻出真实数据比一比，马上给出对或错！
 */
public class ComparisonExpression implements Expression {

    private final String field;
    private final String operator;
    private final String expectedValue;

    public ComparisonExpression(String field, String operator, String expectedValue) {
        this.field = Objects.requireNonNull(field);
        this.operator = Objects.requireNonNull(operator);
        this.expectedValue = Objects.requireNonNull(expectedValue);
    }

    /**
     * 树叶自己算答案：去资料卡里拿出真实值，照着比较符号当场比对！
     */
    @Override
    public boolean interpret(RuleContext context) {
        // 第 1 步：拿着属性名去资料卡里把顾客的真实数据取出来（比如 age -> 25）
        Object actual = context.get(field);
        // 第 2 步：看清楚树叶上印的是哪种比较符号，对应做相等判断或数字比大小
        return switch (operator) {
            // 等于：转成文字后不区分大小写对比（比如 true 和 TRUE 算一样）
            case "==" -> actual.toString().equalsIgnoreCase(expectedValue);
            // 不等于：和“等于”正好反过来
            case "!=" -> !actual.toString().equalsIgnoreCase(expectedValue);
            // 大于、大于等于、小于、小于等于：先把两边都变成小数（double），再比数字大小
            case ">" -> toDouble(actual) > Double.parseDouble(expectedValue);
            case ">=" -> toDouble(actual) >= Double.parseDouble(expectedValue);
            case "<" -> toDouble(actual) < Double.parseDouble(expectedValue);
            case "<=" -> toDouble(actual) <= Double.parseDouble(expectedValue);
            // 遇到不认识的奇怪符号，立刻亮红牌报错
            default -> throw new IllegalArgumentException("Unsupported comparison operator: " + operator);
        };
    }

    // 【辅助代码，先不用细看】把资料卡里拿出来的数字或数字文字统一转成小数，方便比大小
    private double toDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return Double.parseDouble(value.toString());
    }
}
