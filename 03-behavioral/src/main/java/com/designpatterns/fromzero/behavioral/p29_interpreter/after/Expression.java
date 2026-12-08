package com.designpatterns.fromzero.behavioral.p29_interpreter.after;

/**
 * 【角色自我介绍：会自己算答案的“规则树 / 算术小树”统一协议（解释器模式的核心接口）】
 * 把优惠券规则（如 (age > 18 OR vip == true) AND spend >= 1000）像乐高一样搭成一棵规则树：
 * 最底下是“比大小的小叶子”（ComparisonExpression），上面是“并且/或者的树枝节点”（AndExpression / OrExpression）。
 * 不管是一片小叶子还是一整棵套满括号的大树，对外都只有一个按钮：interpret(RuleContext)！
 * （实用提醒：真实项目别自己手写小语言，规则一复杂直接用现成的规则引擎或表达式工具更省心。）
 */
public interface Expression {

    /**
     * 把一位顾客的资料卡递给这棵积木小树，问它：“这位顾客符不符合这条规则呀？”
     *
     * @param context 装着顾客各项属性（年龄、是不是 VIP、消费金额等）的资料卡
     * @return true 表示符合规则，false 表示不符合
     */
    boolean interpret(RuleContext context);
}
