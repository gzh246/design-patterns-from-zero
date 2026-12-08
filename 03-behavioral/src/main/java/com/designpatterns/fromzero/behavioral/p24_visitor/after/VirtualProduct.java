package com.designpatterns.fromzero.behavioral.p24_visitor.after;

/**
 * 【角色自我介绍：“虚拟商品”小朋友（不用寄快递的电子卡券，比如年卡会员）】
 *
 * 他稳稳坐在教室里，身上只有三张小卡片：名字、面值、折扣率（比如 0.8 代表打八折）。
 * 同样地，以后不管再多加十种新的体检项目，他这身代码一行都不用改动！
 */
public class VirtualProduct implements Product {

    /** 虚拟商品的名字（比如“年卡会员”）。 */
    private final String name;
    /** 卡片原本的面值（比如 100 元）。 */
    private final double faceValue;
    /** 折扣率（比如 0.8 表示按八折算钱）。 */
    private final double discountRate;

    public VirtualProduct(String name, double faceValue, double discountRate) {
        this.name = name;
        this.faceValue = faceValue;
        this.discountRate = discountRate;
    }

    public String getName() {
        return name;
    }

    public double getFaceValue() {
        return faceValue;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    /**
     * 两步精准配对（先按商品类型拐一次，再按操作类型拐一次）：
     * 举起名牌 this 回喊医生，精准落进 visit(VirtualProduct)！
     */
    @Override
    public void accept(ProductVisitor visitor) {
        visitor.visit(this);
    }
}
