package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before;

/**
 * 【优惠券爸爸类】所有折扣券的老祖宗，它对收银台立下过一条铁规矩：
 * 不管怎么打折，calcPrice 算出来的应付金额绝对 >= 0，绝不能算出负数让顾客倒赚咱们的钱！
 */
public class Coupon {

    // 折扣比例（比如 0.8 就是打 8 折）；protected 表示自己和子类能看，final 贴封条不准中途改折扣
    protected final double discount;

    // 构造方法：印出这张折扣券时，把折扣比例记下来
    public Coupon(double discount) {
        this.discount = discount;
    }

    // 核心算价方法：按折扣算完后，还要用 Math.max(..., 0.0) 守住“最低 0 元、绝不为负”的底线承诺
    public double calcPrice(double originalPrice) {
        // 原价乘以折扣比例（比如 100 * 0.8 = 80）
        double result = originalPrice * this.discount;
        // 哪怕算出来小于 0，也强行托底成 0.0，死守爸爸立下的规矩
        return Math.max(result, 0.0);
    }
}
