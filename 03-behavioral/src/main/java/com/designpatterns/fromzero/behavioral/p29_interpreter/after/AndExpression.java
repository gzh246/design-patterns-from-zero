package com.designpatterns.fromzero.behavioral.p29_interpreter.after;

import java.util.Objects;

/**
 * 【角色自我介绍：“并且（AND）”树枝节点】
 * 左手拉着一棵左边小树，右手拉着一棵右边小树；只有“左边成立并且右边也成立”，才点头说对（true）！
 */
public class AndExpression implements Expression {

    private final Expression left;
    private final Expression right;

    public AndExpression(Expression left, Expression right) {
        this.left = Objects.requireNonNull(left);
        this.right = Objects.requireNonNull(right);
    }

    @Override
    public boolean interpret(RuleContext context) {
        // 先问左边小树，只要左边已经不成立就直接返回 false，右边都不用再问！
        return left.interpret(context) && right.interpret(context);
    }
}
