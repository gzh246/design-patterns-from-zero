package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before;

/**
 * 【反面教材】想加新券种就得拿锯子改老代码，没有留出“加新类扩展”的口子（违反开闭原则）。
 * 这个算价器把所有优惠券规则全用 if-else 焊死在同一个方法里。
 * 以后商场只要新推出一种“满 200 减 50 券（fullReduction）”，不拆开修改这里的老代码根本用不了！
 */
public class CouponCalculator {

    // 算折后价：传入优惠券种类名字（type）和商品原价（amount）
    public double calculate(String type, double amount) {
        // 【痛点核心】所有券种全挤在这一串 if-else 里，每上一种新促销活动都得动这个核心算钱方法
        if ("percent".equals(type)) {
            // 8 折券：原价乘以 0.8（比如 100 元变成 80 元）
            return amount * 0.8;
        } else if ("fixed".equals(type)) {
            // 直减 20 元券：Math.max(..., 0.0) 用来托底，保证减完最低也是 0 元，不会变成负数倒贴钱
            return Math.max(amount - 20.0, 0.0);
        } else if ("newUser".equals(type)) {
            // 新人半价券：直接打 5 折，原价乘以 0.5
            return amount * 0.5;
        }
        // 【静默暗雷】如果不改老代码、直接传新券 "fullReduction"，会悄悄滑到这里按原价收费，顾客白用了券！
        return amount;
    }
}
