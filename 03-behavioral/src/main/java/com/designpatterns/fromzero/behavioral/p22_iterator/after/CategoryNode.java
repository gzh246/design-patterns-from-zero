package com.designpatterns.fromzero.behavioral.p22_iterator.after;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 【角色自我介绍：商品分类大树上的“一根树枝”（树节点数据类）】
 *
 * 想象超市里的商品分类像一棵会分叉的大树：
 * “全部商品”是树干，下面长出“数码家电”这根大树枝，大树枝下面又长出“手机”这根小树枝。
 * 每一根树枝（CategoryNode）上都可以同时放两样东西：
 * 1. 直接挂在这根树枝上的商品列表（products）；
 * 2. 从这根树枝再分叉出去的子分类树枝（subCategories）。
 */
public class CategoryNode {

    /** 这根分类树枝的名字，比如“数码家电”或“手机”。 */
    private final String name;
    /** 直接摆在这个分类下面的商品列表。 */
    private final List<Product> products = new ArrayList<>();
    /** 这个分类下面再细分出来的子分类列表（树枝分叉）。 */
    private final List<CategoryNode> subCategories = new ArrayList<>();

    public CategoryNode(String name) {
        this.name = Objects.requireNonNull(name, "name must not be null");
    }

    public String getName() {
        return name;
    }

    public void addProduct(Product product) {
        products.add(Objects.requireNonNull(product, "product must not be null"));
    }

    public void addSubCategory(CategoryNode subCategory) {
        subCategories.add(Objects.requireNonNull(subCategory, "subCategory must not be null"));
    }

    // 【辅助代码，先不用细看】返回只读列表，防止外面直接乱改
    public List<Product> getProducts() {
        return Collections.unmodifiableList(products);
    }

    public List<CategoryNode> getSubCategories() {
        return Collections.unmodifiableList(subCategories);
    }
}
