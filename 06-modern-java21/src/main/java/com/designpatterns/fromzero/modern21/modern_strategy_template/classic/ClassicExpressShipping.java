package com.designpatterns.fromzero.modern21.modern_strategy_template.classic;

/**
 * 【老写法：特快专递运费策略类】
 * 和普通快递一样，为了这一行简单的加急公式，老写法又得单独盖一间“小房子”（再建一个类文件）。
 * 如果以后再来“次日达”“隔日达”“极速达”，文件夹里很快就会堆满几十个只有一行代码的小类！
 */
public class ClassicExpressShipping implements ClassicShippingStrategy {
    @Override
    public double calculate(double weightKg, double distanceKm) {
        // 特快专递按重量每公斤收 2 块，再加上 15 块钱的“加急飞机票”起步费
        return weightKg * 2.0 + 15.0;
    }
}
