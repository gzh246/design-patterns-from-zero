package com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic;

/**
 * 【老写法：传统实体商品类（比如书本、玩具）】—— 对比旁边 1 行搞定的 Java 16 modern.Physical！
 *
 * 没有 record 时，为了存 3 个只读属性（编号、价格、重量），不得不手写字段 + 构造器 + 3 个 getter；
 * 更无奈的是，为了配合传统访问者模式，它还得自己背着一个 accept 传球方法。
 */
public class ClassicPhysical implements ClassicProduct {
    // 实体商品的 3 条只读属性：商品编号、标价、重量（公斤）
    private final String sku;
    private final double price;
    private final double weightKg;

    // 手写构造器：把 3 项商品信息逐个装进字段里（有了 record 之后这几行全都能删掉）
    public ClassicPhysical(String sku, double price, double weightKg) {
        this.sku = sku;
        this.price = price;
        this.weightKg = weightKg;
    }

    public String getSku() {
        return sku;
    }

    public double getPrice() {
        return price;
    }

    public double getWeightKg() {
        return weightKg;
    }

    @Override
    public <R> R accept(ClassicProductVisitor<R> visitor) {
        // “接力传球”现场：
        // 第 1 跳：程序先找到真正藏在盲盒里的 ClassicPhysical，走进这个 accept 方法；
        // 第 2 跳：商品自己大喊“我是实体商品！”，把确切类型的自己（this）反手塞给 visitor.visitPhysical(this)，
        // 让算价格员或算运费员按实体商品的规矩往下算！
        return visitor.visitPhysical(this);
    }
}
