package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after;

/**
 * 【守规矩的折扣券】只管按比例打折（比如 8 折），老老实实签了 PriceCalculator 统一算价合同。
 * implements PriceCalculator 表示“照着合同规矩干活”，不再强迫别的券来认自己当爸爸！
 */
public class DiscountCoupon implements PriceCalculator {

    // 折扣比例（0 到 1 之间的小数，如 0.8 代表 8 折）；final 贴了封条，发券后不准偷偷修改
    private final double discount;

    // 构造方法：印券时先严格安检，防止有人传一个荒唐的负数折扣或者大于 1 的涨价折扣
    public DiscountCoupon(double discount) {
        // 如果折扣小于 0 或大于 1，直接亮红灯报错，把错误拦在诞生那一刻
        if (discount < 0 || discount > 1) {
            throw new IllegalArgumentException("折扣必须在 [0, 1] 之间");
        }
        // 检查通过，安心存好折扣比例
        this.discount = discount;
    }

    // 兑现算价合同：原价乘以折扣，并用 Math.max(..., 0.0) 兜底，绝对不会算出负数！
    @Override
    public double calcPrice(double originalPrice) {
        return Math.max(originalPrice * discount, 0.0);
    }
}
