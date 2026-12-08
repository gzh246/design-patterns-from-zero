package com.designpatterns.fromzero.behavioral.p24_visitor.after;

/**
 * 【角色自我介绍：“实物商品”小朋友（摸得着、要寄快递的那种，比如机械键盘）】
 *
 * 他乖乖坐在教室里，只保管自己的基本资料：名字、单价、重量（公斤）。
 * 至于怎么算总价、怎么算运费、怎么打对账单，他统统不管——谁来查他，他就举起名牌配合体检！
 */
public class PhysicalProduct implements Product {

    /** 商品名称（比如“机械键盘”）。 */
    private final String name;
    /** 商品单价（元）。 */
    private final double unitPrice;
    /** 商品重量（公斤，算运费医生会用到它）。 */
    private final double weightKg;

    public PhysicalProduct(String name, double unitPrice, double weightKg) {
        this.name = name;
        this.unitPrice = unitPrice;
        this.weightKg = weightKg;
    }

    public String getName() {
        return name;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getWeightKg() {
        return weightKg;
    }

    /**
     * 两步精准配对（先按商品类型拐一次，再按操作类型拐一次）：
     * 外层调 accept 拐进实物商品，这里举起名牌 this 回喊医生，精准落进 visit(PhysicalProduct)！
     */
    @Override
    public void accept(ProductVisitor visitor) {
        visitor.visit(this);
    }
}
