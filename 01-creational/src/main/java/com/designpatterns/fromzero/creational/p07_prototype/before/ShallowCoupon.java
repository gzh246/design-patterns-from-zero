package com.designpatterns.fromzero.creational.p07_prototype.before;

import java.util.List;

/**
 * 【反面教材 #07】直接用 super.clone() 做“浅拷贝”的大促优惠券（ShallowCoupon）。
 *
 * 用生活来打比方：
 * 双十一要从 1 张母版券复印出几百张活动券，程序员图省事直接调了 Java 默认的 super.clone()。
 * 表面上看起来每张券都有自己的名字和减免金额（数字类型像抄了新纸片，各改各的不影响），
 * 可是 applicableSkuIds（适用商品列表）就像一间装着商品的大屋子——
 * super.clone() 偷懒，只把门牌号抄了一张纸条，根本没盖新屋子！
 * 结果模板券和几百张克隆券全指着同一间屋子（同一个 List）；
 * 运营同学刚把最后一张券屋子里的商品换掉，回头一看，模板券和之前所有券全被偷偷改串了！
 */
// implements Cloneable = 给类贴个“允许调 super.clone()”的标签（Java 早期留下的老设计，有很多坑）
public class ShallowCoupon implements Cloneable {

    // 优惠券编号（如 "PROMO-TEMPLATE"）
    private String couponCode;
    // 优惠减免金额（基本类型 double，复印时直接复制数值本身，各自独立）
    private double discountAmount;
    // 【藏雷字段】适用商品清单（引用类型 List：变量里存的其实是这间屋子的“门牌号/内存地址”！）
    private List<String> applicableSkuIds;

    // 构造方法：填好券号、减免金额和适用商品列表，造出一张优惠券
    public ShallowCoupon(String couponCode, double discountAmount, List<String> applicableSkuIds) {
        this.couponCode = couponCode;
        this.discountAmount = discountAmount;
        this.applicableSkuIds = applicableSkuIds;
    }

    // 【事故爆雷方法】浅拷贝克隆入口
    @Override
    public ShallowCoupon clone() {
        try {
            // 【爆雷行！】super.clone() 默认做的是“浅拷贝”——只把门牌号抄了一张纸条，两张券其实指向同一间屋子（同一个 List）！
            // discountAmount 是数字，各自独立互不打扰；
            // 但 applicableSkuIds 只复制了门牌号，改了新券里的清单，母版券和所有兄弟券的清单全跟着遭殃！
            return (ShallowCoupon) super.clone();
        } catch (CloneNotSupportedException e) {
            // 已经声明了 implements Cloneable，正常不会走到这里，兜底转成断言错误
            throw new AssertionError(e);
        }
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public List<String> getApplicableSkuIds() {
        return applicableSkuIds;
    }

    public void setApplicableSkuIds(List<String> applicableSkuIds) {
        this.applicableSkuIds = applicableSkuIds;
    }
}
