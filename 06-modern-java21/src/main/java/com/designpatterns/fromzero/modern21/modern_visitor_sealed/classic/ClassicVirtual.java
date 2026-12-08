package com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic;

/**
 * 【老写法：传统虚拟商品类（比如电子会员卡、游戏点券）】—— 对比旁边 1 行搞定的 modern.Virtual！
 *
 * 它压根没有重量、不用寄快递，只有“编号 + 价格”两项数据，
 * 却依然要老老实实手写构造器、getter，还要加上 accept 传球样板，代码足足长了好几倍。
 */
public class ClassicVirtual implements ClassicProduct {
    // 虚拟商品只有两条只读信息：商品编号和标价（没有重量）
    private final String sku;
    private final double price;

    // 手写构造器：初始化编号与价格
    public ClassicVirtual(String sku, double price) {
        this.sku = sku;
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public <R> R accept(ClassicProductVisitor<R> visitor) {
        // 接力传球第 2 跳：大喊“我是虚拟商品！”，把自己（ClassicVirtual）交给访问者的 visitVirtual 窗口
        return visitor.visitVirtual(this);
    }
}
