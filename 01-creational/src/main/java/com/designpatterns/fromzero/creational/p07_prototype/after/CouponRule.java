package com.designpatterns.fromzero.creational.p07_prototype.after;

import java.io.Serial;
import java.io.Serializable;

/**
 * 【角色介绍·优惠券里的“使用门槛小册子”（嵌套子对象）】优惠券规则类（CouponRule）。
 *
 * 用生活来打比方：
 * 一张优惠券除了面额和适用商品清单，肚子里还夹着一本“使用门槛说明书”（满多少钱能用、几天内有效）。
 * 这就是“对象里套着另一个对象（多层嵌套）”！
 * 深拷贝时，不光要把商品清单重抄一份，还要把这本小册子也重新印一本独立的，否则两张券又会共用同一本小册子！
 */
// implements Serializable = 签下“允许打包成字节邮寄”合同，这样 DeepCoupon 就能用序列化法把它一起深拷贝
public class CouponRule implements Serializable {

    // 【辅助代码，先不用细看】序列化版本号，给序列化深拷贝用
    @Serial
    private static final long serialVersionUID = 1L;

    // 消费满多少元才能使用这张券（例如满 100 元减 20 元里的 100.0）
    private double minSpend;
    // 领取后多少天内有效（例如 7 天）
    private int validDays;

    // 普通构造方法：从零新建一本使用门槛小册子
    public CouponRule(double minSpend, int validDays) {
        this.minSpend = minSpend;
        this.validDays = validDays;
    }

    // 【拷贝构造方法】照着原版小册子 source，拿新纸重新抄出一本完全独立的新册子！
    // 这样改新券的门槛或有效期时，绝对不会污染母版券的小册子！
    public CouponRule(CouponRule source) {
        this.minSpend = source.minSpend;
        this.validDays = source.validDays;
    }

    public double getMinSpend() {
        return minSpend;
    }

    public void setMinSpend(double minSpend) {
        this.minSpend = minSpend;
    }

    public int getValidDays() {
        return validDays;
    }

    public void setValidDays(int validDays) {
        this.validDays = validDays;
    }
}
