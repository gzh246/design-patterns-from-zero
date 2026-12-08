package com.designpatterns.fromzero.behavioral.p15_strategy.before;

/**
 * 【角色自我介绍】我是改造前的“大杂烩运费计算器”（反面教材）。
 *
 * 生活比喻：好比出门去公园，你可以坐公交、坐地铁或打车，目的地都一样，
 * 但如果把所有交通工具的计费规则全抄在同一张揉成一团的草稿纸上，
 * 用一长串 if / else if 死死焊在一起，就会很麻烦：
 * 以后新开一条“次日达”或“冷链”线路，必须拿红笔划开老代码硬塞新分支，
 * 一不小心改错了，原来好好的普通快递、加急快递也可能跟着算错账！
 */
public class MonolithicShippingCalculator {

    /**
     * 一锅端算运费：按快递名字挨个比对，匹配到哪条分支就用哪条公式。
     */
    public double calcShippingFee(String type, double weightKg, double distanceKm) {
        // 第 1 条写死分支：普通快递，每公斤收 2 元
        if ("normal".equals(type)) {
            return weightKg * 2.0;
        // 第 2 条写死分支：加急快递，每公斤 2 元再加 15 元加急费
        } else if ("express".equals(type)) {
            return weightKg * 2.0 + 15.0;
        // 第 3 条写死分支：同城闪送，按距离算，每公里收 3 元
        } else if ("sameCity".equals(type)) {
            return distanceKm * 3.0;
        }
        // 只要遇到没提前写死的新方式（比如 "nextDay"），就只能直接报错罢工
        throw new UnsupportedOperationException("Unsupported shipping type without modifying monolith: " + type);
    }
}
