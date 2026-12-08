package com.designpatterns.fromzero.structural.p13_composite.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是单独放在桌上的“一颗苹果”（单个商品）！
 * 想想电脑里“文件夹套文件”或者水果店里“大箱子套苹果”的场景：
 * 在没学组合模式之前，我和装苹果的大箱子（Category）压根没签同一份合同（没有共同接口）！
 * 结果别人来数苹果、算总价时，每次都得先拿放大镜看一眼：“你到底是个苹果，还是个箱子？”
 */
public class Product {
    private final String name;
    private final double price;

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }
}
