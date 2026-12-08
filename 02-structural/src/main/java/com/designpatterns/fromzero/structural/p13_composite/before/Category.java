package com.designpatterns.fromzero.structural.p13_composite.before;

import java.util.ArrayList;
import java.util.List;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是装东西用的“分类大箱子 / 文件夹”！
 * 因为“小箱子（Category）”和“苹果（Product）”没签同一份合同，我肚子里没法把它们放进同一个列表，
 * 被迫硬生生劈成两个抽屉：一个专门装小箱子（subCategories），一个专门装苹果（products）！
 * 外面每写一个统计功能，都得同时翻我两个抽屉，麻烦极了！
 */
public class Category {
    // 这个箱子/文件夹的标签名字（比如 "电器" 或 "手机"）
    private final String name;
    // 抽屉 1：只能放更小的子箱子（子分类）
    private final List<Category> subCategories = new ArrayList<>();
    // 抽屉 2：只能放单个商品（苹果）——和上面被迫分家，无法统一遍历！
    private final List<Product> products = new ArrayList<>();

    public Category(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addSubCategory(Category category) {
        subCategories.add(category);
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public List<Category> getSubCategories() {
        return subCategories;
    }

    public List<Product> getProducts() {
        return products;
    }
}
