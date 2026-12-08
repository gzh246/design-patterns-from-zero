package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after;

/**
 * 【改邪归正的膨胀立减券】道不同不相为谋，别硬认亲戚当爸爸，自己守好底线规矩。
 * 它不再强行 extends 折扣券，而是独立 implements（签了）PriceCalculator 合同，
 * 并且老老实实守住“算完账绝不能小于 0”的底线，再也不会闹出倒贴钱的笑话！
 */
public class InflationCoupon implements PriceCalculator {

    // 膨胀后的立减金额（比如 50 元）；final 贴了封条，面额一旦确定就不准乱改
    private final double deduction;

    // 构造方法：印券时先检查抵扣额是不是负数（哪有让人越减越贵的负面额券？）
    public InflationCoupon(double deduction) {
        // 如果面额小于 0，当场报警拦截
        if (deduction < 0) {
            throw new IllegalArgumentException("抵扣金额不能为负");
        }
        // 安检通过，记下这张券能减多少钱
        this.deduction = deduction;
    }

    @Override
    public double calcPrice(double originalPrice) {
        // 【拆雷成功！】用 Math.max(..., 0.0) 死守底线：30 元商品用 50 元券，减出 -20 后立刻托底成 0.0（免单），绝不倒贴钱！
        return Math.max(originalPrice - deduction, 0.0);
    }
}
