package com.designpatterns.fromzero.modern21.modern_strategy_template.modern;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 【新写法：Java 8 Consumer 回调 + 组合，替代传统继承式模板方法】
 *
 * 给 10 岁孩子的大白话解释：
 * - 什么是 Consumer<X>？
 *       它就是“一个吃进一张订单（这里是带着订单号和记录本的 FlowStepCollector）、干完活不吐结果的小工人”！
 * - 对比老写法 ClassicAbstractOrderFlow：
 *       老办法每加一种支付方式，就要新建一个子类去继承父类；
 *       新办法把不变的大流程留在方法里，谁来下单，就把“具体怎么付钱”写成一张 Lambda 小纸条递给 customAction，
 *       一个子类都不用建！（这就是大家常说的“组合优于继承”。）
 * - 退回边界：如果一条流水线里要传 4、5 个互相牵扯的钩子步骤，塞一堆 Lambda 参数会把人看花眼，那时再退回独立类或钩子接口。
 */
public class ModernOrderFlow {

    // 用 Java 16 record（一行顶 30 行的只读小卡片）把“订单号 + 步骤记录本”打包递给小工人
    public record FlowStepCollector(String orderId, List<String> steps) {
        // 小工人干完活调用 add(...)，往记录本上记一笔流水账
        public void add(String step) {
            steps.add(step);
        }
    }

    public List<String> executeOrderFlow(String orderId, Consumer<FlowStepCollector> customAction) {
        // 准备一本崭新的空白工作记录本，并把订单号和记录本装进小卡片里
        List<String> steps = new ArrayList<>();
        FlowStepCollector collector = new FlowStepCollector(orderId, steps);
        // 固定骨架第 1 步（所有订单都必须先做）：校验订单
        collector.add("VALIDATE:" + orderId);
        // 变化步骤第 2 步：把订单小卡片喂给外部传进来的 Consumer 小工人，喊一声 accept(...) 让它干活！
        // 调用方传支付宝 Lambda 就走支付宝，传微信 Lambda 就走微信，完全不需要子类继承
        customAction.accept(collector);
        // 固定骨架第 3 步（所有订单都必须最后做）：审计留档
        collector.add("AUDIT:" + orderId);
        // 返回不可修改的复印件，保护刚才记好的执行轨迹不被外面改坏
        return List.copyOf(steps);
    }
}
