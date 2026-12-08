package com.designpatterns.fromzero.modern21.modern_strategy_template.modern;

import java.util.Map;
import java.util.function.BiFunction;

/**
 * 【新写法：Java 8 BiFunction + Lambda + Map.of 轻量化策略模式】
 *
 * 给 10 岁孩子的大白话解释：
 * - BiFunction<Double, Double, Double> 是什么？
 *       它就是“一个收两张数字卡片（重量、距离）、吐出一张算好的运费卡片的小机器”！
 *       Java 已经帮我们造好了这种通用接口，再也不用像 classic/ 那样手写 ClassicShippingStrategy 了。
 * - (w, d) -> w * 2.0（Lambda 表达式）是什么？
 *       箭头左边 (w, d) 是拿进来的材料（重量、距离），右边 w * 2.0 是算出来的结果，
 *       不用为了这一行小公式专门盖一间房子（建一个独立 .java 类）！
 * - 什么时候千万别用 Lambda？（见旁边 boundary/GiantLambdaIncident 与 ColdChainShippingStrategy）：
 *       三五行公式用 Lambda 爽，但几十行带风控/查库/多步校验硬塞进 Lambda 就像把整桌菜搅成一锅粥，
 *       半夜报错只看到 lambda$... 根本找不到哪行炸了，这时就该老老实实写独立类！
 */
public class ModernShippingStrategies {

    // 用一张不可修改的“运费公式对照表（Map.of）”把 3 个小机器收进抽屉，直接取代 classic/ 里的 4 个类文件
    private final Map<String, BiFunction<Double, Double, Double>> strategies = Map.of(
            // 普通快递小机器：吃进重量 w 和距离 d，吐出“重量 × 2 元”
            "normal", (w, d) -> w * 2.0,
            // 特快专递小机器：吃进重量 w 和距离 d，吐出“重量 × 2 元 + 15 元加急费”
            "express", (w, d) -> w * 2.0 + 15.0,
            // 同城闪送小机器：吃进重量 w 和距离 d，只看距离，吐出“距离 × 3 元”
            "sameCity", (w, d) -> d * 3.0
    );

    public double calculate(String type, double weightKg, double distanceKm) {
        // 第 1 步：拿快递类型名字（如 "express"）去抽屉里翻出对应的算账小机器
        BiFunction<Double, Double, Double> fn = strategies.get(type);
        // 第 2 步：如果查无此项（比如传了个瞎编的 "rocket"），立刻报错提醒，不胡乱算账
        if (fn == null) {
            throw new IllegalArgumentException("Unsupported shipping type: " + type);
        }
        // 第 3 步：按一下小机器的启动按钮 apply(...)，塞进重量和距离卡片，拿回算好的运费！
        return fn.apply(weightKg, distanceKm);
    }
}
