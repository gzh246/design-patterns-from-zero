package com.designpatterns.fromzero.behavioral.p29_interpreter.before;

import java.util.Map;

/**
 * 【角色自我介绍：拿大菜刀 String.split 硬切规则的“旧版粗暴算分器”（Before 反例）】
 *
 * 没把规则搭成“算术小树”之前，有人图省事，直接拿 String.split 硬切字符串：
 * 先按 OR 切几段，再按 AND 切几段，最后按空格切成 3 块。
 * 遇到平平直直的简单句子 age > 18 AND spend >= 1000 勉强能蒙混过关；
 * 可只要句子里一加上括号 (age > 18 OR vip == true) AND spend >= 1000，
 * 大菜刀根本看不懂括号，一刀下去直接把 "(age" 切成了字段名，当场卡壳报错！
 */
public class NaiveRuleEvaluator {

    /**
     * 第 1 刀：不看括号直接拿 "OR" 把整句话乱切一通，只要有一段对了就返回 true。
     */
    public boolean evaluate(String rule, Map<String, Object> context) {
        // 遇到 "(age > 18 OR vip == true) AND spend >= 1000" 时，这盲目一刀会把括号生生劈成两半！
        String[] orParts = rule.split("\\s+OR\\s+");
        for (String orPart : orParts) {
            if (evaluateAndGroup(orPart, context)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 第 2 刀：再把每一小段按 "AND" 切开，要求切出来的每条子句都成立。
     */
    private boolean evaluateAndGroup(String group, Map<String, Object> context) {
        String[] andParts = group.split("\\s+AND\\s+");
        for (String clause : andParts) {
            if (!evaluateClause(clause.trim(), context)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 第 3 刀：硬按空格拆成「字段 + 符号 + 值」三段来算（遇到带括号的词立刻翻车！）。
     */
    private boolean evaluateClause(String clause, Map<String, Object> context) {
        String[] tokens = clause.split("\\s+");
        // 既不会剥掉括号，又死板要求恰好切成 3 段
        if (tokens.length != 3) {
            throw new IllegalArgumentException("Invalid clause: " + clause);
        }
        String field = tokens[0];
        String op = tokens[1];
        String rawExpected = tokens[2];

        // 翻车事故现场！当句子带括号时，这里的 field 会变成带左括号的 "(age"，
        // 去资料卡里查 "(age" 根本查不到（返回 null），直接炸出异常！
        Object actual = context.get(field);
        if (actual == null) {
            throw new IllegalArgumentException("Cannot parse field token (nested parentheses broke split): " + field);
        }
        // 只写死支持了三种比较符号，扩展起来也很死板
        return switch (op) {
            case ">" -> Double.parseDouble(actual.toString()) > Double.parseDouble(rawExpected);
            case ">=" -> Double.parseDouble(actual.toString()) >= Double.parseDouble(rawExpected);
            case "==" -> actual.toString().equals(rawExpected);
            default -> throw new IllegalArgumentException("Unsupported operator: " + op);
        };
    }
}
