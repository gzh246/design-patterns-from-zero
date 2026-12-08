package com.designpatterns.fromzero.behavioral.p29_interpreter.after;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 【角色自我介绍：把文字规则拼成“规则树”的搭积木老师傅】
 * 分两步把一串规则文字（如 "(age > 18 OR vip == true) AND spend >= 1000"）搭成会自己算答案的规则树：
 * 1. 先把一整句话切成一个个小词块；
 * 2. 再按“括号最先算 > AND 先算 > OR 后算”三层顺序拼成一棵规则树。
 */
public class RuleParser {

    /** 递进来一句文字规则，还给你一棵搭好的规则树。 */
    public Expression parse(String ruleText) {
        Objects.requireNonNull(ruleText, "ruleText must not be null");
        // 第 1 步：把一整句话切成一个个小词块
        List<String> tokens = tokenize(ruleText);
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Rule expression must not be empty");
        }
        // 第 2 步：派出“指路的小手指”从第 0 个词块开始指路，从最外层拼起规则树
        Cursor cursor = new Cursor(tokens);
        Expression ast = parseOr(cursor);
        // 第 3 步：拼完检查词块是否用光；末尾还有多余词块说明规则写错了
        if (cursor.hasMore()) {
            throw new IllegalArgumentException("Unexpected trailing token: " + cursor.peek());
        }
        return ast;
    }

    /** 第 1 层（优先级最低）：用“或者（OR）”树枝节点把一串 AND 小树接起来。 */
    private Expression parseOr(Cursor cursor) {
        Expression left = parseAnd(cursor);
        while (cursor.hasMore() && "OR".equalsIgnoreCase(cursor.peek())) {
            cursor.consume();
            Expression right = parseAnd(cursor);
            left = new OrExpression(left, right);
        }
        return left;
    }

    /** 第 2 层（优先级中等）：用“并且（AND）”树枝节点把紧挨着的括号/叶子接起来。 */
    private Expression parseAnd(Cursor cursor) {
        Expression left = parsePrimary(cursor);
        while (cursor.hasMore() && "AND".equalsIgnoreCase(cursor.peek())) {
            cursor.consume();
            Expression right = parsePrimary(cursor);
            left = new AndExpression(left, right);
        }
        return left;
    }

    /** 第 3 层（优先级最高）：遇到括号就先拼括号里的整棵小树，否则拼一片“比大小的小叶子”。 */
    private Expression parsePrimary(Cursor cursor) {
        if (!cursor.hasMore()) {
            throw new IllegalArgumentException("Unexpected end of rule expression");
        }
        // 看到左括号 "("：把括号里面的内容当成独立小树先完整拼出来，再核对右括号 ")" 配对
        if ("(".equals(cursor.peek())) {
            cursor.consume();
            Expression nested = parseOr(cursor);
            if (!cursor.hasMore() || !")".equals(cursor.peek())) {
                throw new IllegalArgumentException("Missing closing parenthesis ')'");
            }
            cursor.consume();
            return nested;
        }
        // 不是括号，就是一片“比大小的小叶子”：字段 + 比较符号 + 目标值（比如 age > 18）
        String field = cursor.consume();
        String op = cursor.consume();
        String expected = cursor.consume();
        return new ComparisonExpression(field, op, expected);
    }

    // 【辅助代码，先不用细看】小剪刀：把一整句话切成一个个小词块（跳过空格、把左右括号单独切出来）
    private List<String> tokenize(String input) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            if (Character.isWhitespace(ch)) {
                flushToken(current, tokens);
            } else if (ch == '(' || ch == ')') {
                flushToken(current, tokens);
                tokens.add(String.valueOf(ch));
            } else {
                current.append(ch);
            }
        }
        flushToken(current, tokens);
        return tokens;
    }

    private void flushToken(StringBuilder current, List<String> tokens) {
        if (!current.isEmpty()) {
            tokens.add(current.toString());
            current.setLength(0);
        }
    }

    // 【辅助代码，先不用细看】指路的小手指：记着现在读到了第几个小词块（还有词吗 / 偷看一眼 / 拿走并往后挪一格）
    private static final class Cursor {
        private final List<String> tokens;
        private int pos = 0;

        private Cursor(List<String> tokens) {
            this.tokens = tokens;
        }

        private boolean hasMore() {
            return pos < tokens.size();
        }

        private String peek() {
            return tokens.get(pos);
        }

        private String consume() {
            if (!hasMore()) {
                throw new IllegalArgumentException("Unexpected end of tokens");
            }
            return tokens.get(pos++);
        }
    }
}
