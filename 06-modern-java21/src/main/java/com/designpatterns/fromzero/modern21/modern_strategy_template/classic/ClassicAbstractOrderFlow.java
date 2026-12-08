package com.designpatterns.fromzero.modern21.modern_strategy_template.classic;

import java.util.ArrayList;
import java.util.List;

/**
 * 【老写法：传统模板方法（抽象父类流水线）】
 * 给 10 岁孩子打个比方：
 * 这就像一条固定的工厂流水线——“第 1 步先验票（VALIDATE）-> 第 2 步空出来留给子类自己付钱（doPay）-> 第 3 步盖审计章（AUDIT）”。
 * 痛点在哪？为了填空第 2 步那一小行支付代码，每加一种支付渠道（支付宝、微信、银联、云闪付……），
 * 你都必须生一个新子类去 extends 这位父类，家里很快就会长出一棵庞大的继承家族树！
 * 对比旁边 modern.ModernOrderFlow，直接把“付钱动作”当小纸条传进去，一个子类都不用建。
 */
public abstract class ClassicAbstractOrderFlow {

    // 流水线自带的“工作记录本”，按顺序记下每一步干了什么活
    private final List<String> trace = new ArrayList<>();

    // 加了 final 锁死大流程顺序：子类绝对不许乱改“先验票、再付钱、后审计”的规矩
    public final List<String> execute(String orderId) {
        // 固定第 1 步：不管谁来下单，先验单号合法性
        trace.add("VALIDATE:" + orderId);
        // 变化的第 2 步：把接力棒交给子类，具体怎么付钱由支付宝/微信子类各自决定
        doPay(orderId);
        // 固定第 3 步：付完钱统一留审计档案
        trace.add("AUDIT:" + orderId);
        // 返回一份“只读复印件”，防止外面把流水线的记录本乱涂乱画
        return List.copyOf(trace);
    }

    // 留给子类的登记笔：子类付完钱后调用它，把自己的战绩写进同一本记录本里
    protected void recordStep(String step) {
        trace.add(step);
    }

    // 故意留空的“填空题”：由具体子类（支付宝/微信）各自填上扣款逻辑
    protected abstract void doPay(String orderId);
}
