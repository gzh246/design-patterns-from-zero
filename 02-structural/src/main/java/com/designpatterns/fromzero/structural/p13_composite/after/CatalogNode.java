package com.designpatterns.fromzero.structural.p13_composite.after;

/**
 * 【角色自我介绍 · 组合模式总合同】嗨，我是“文件夹套文件 / 箱子套苹果”的统一合同接口！
 * 不管是“单个苹果（Product）”还是“装满小箱子和苹果的大箱子（Category）”，全都签我这一份合同；
 * 从此外面数总数喊 count()、算总价喊 totalPrice()，彻底扔掉满屏 instanceof 分支！
 */
public interface CatalogNode {
    // 报出你的名字（是商品就报商品名，是分类箱就报分类名）
    String getName();

    // 问你里面一共有几件商品（单个商品回 1，分类大箱子自动把里面的小箱子和商品全加起来）
    int count();

    // 问你一共值多少钱（单个商品报单价，分类大箱子自动递归算出整棵树的总价）
    double totalPrice();
}
