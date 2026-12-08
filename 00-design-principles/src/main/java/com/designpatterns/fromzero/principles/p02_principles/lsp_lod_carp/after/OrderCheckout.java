package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after;

/**
 * 【改良版安全收银台】现在只认 PriceCalculator 统一算价合同，任何守规矩的券都能放心替换上场！
 * 不论递进来的是打折券还是膨胀立减券，这里还顺手多加了一层“>= 0”双保险，做到万无一失。
 */
public class OrderCheckout {

    // 结账下单：接过用户钱包、任意一份算价合同实现（calculator）和商品原价
    public double placeOrder(UserAccount user, PriceCalculator calculator, double originalPrice) {
        // 第 1 步：请算价器算完折后价，再用 Math.max(..., 0.0) 上一道双保险，确保实付金额绝对 >= 0
        double finalPrice = Math.max(calculator.calcPrice(originalPrice), 0.0);
        // 第 2 步：通知带防盗门的安全钱包扣款
        user.deductBalance(finalPrice);
        // 第 3 步：把本次实际扣掉的金额返回给调用方确认
        return finalPrice;
    }
}
