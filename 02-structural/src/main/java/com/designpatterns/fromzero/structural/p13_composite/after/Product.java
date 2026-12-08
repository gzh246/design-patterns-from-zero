package com.designpatterns.fromzero.structural.p13_composite.after;

import java.util.Objects;

/**
 * 【角色自我介绍 · 组合重构版：叶子节点】嗨，我是签了统一合同的“单个苹果 / 单个文件”（叶子商品）！
 * 就像电脑里的单个文件不能再点进去建子文件夹一样，我是整棵目录树最末端的“终点站”：
 * 当大箱子一路往下问“你有几件？多少钱？”问到我头顶时，我直接报出“1 件、price 元”，递归就稳稳停住了！
 */
public class Product implements CatalogNode {
    // 商品名称（贴好后不可更改）
    private final String name;
    // 商品单价（绝不能是负数）
    private final double price;

    // 贴标签造商品：先做两项安检，趁早把脏数据挡在门外
    public Product(String name, double price) {
        // 安检 1：商品名绝不能是 null
        this.name = Objects.requireNonNull(name, "name must not be null");
        // 安检 2：商品标价不能是负数（免费赠品 0 元允许，负数荒唐直接拒收）
        if (price < 0) {
            throw new IllegalArgumentException("price must be non-negative");
        }
        // 安检全过，记下我的正式价格
        this.price = price;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int count() {
        // 递归终点站：一颗苹果不管怎么数，自己永远算 1 件商品！
        return 1;
    }

    @Override
    public double totalPrice() {
        // 递归终点站：一颗苹果的总价就是我自己的标价！
        return price;
    }
}
