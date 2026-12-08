package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after;

/**
 * 【统一算价合同】谁签了这份合同上场，都必须死守共同的底线规矩（里氏替换原则）。
 * 这份 interface（合同）规定了一条死规矩：
 * 无论你是打折券还是膨胀立减券，算出来的应付金额绝对不能是负数（必须 >= 0），绝不能让顾客倒赚咱们的钱！
 */
public interface PriceCalculator {

    // 合同唯一要求：接过商品原价，返回折后应付金额（硬性底线：返回值必须 >= 0）
    double calcPrice(double originalPrice);
}
