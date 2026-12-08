package com.designpatterns.fromzero.structural.p13_composite.after;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 【角色自我介绍 · 组合重构版：分类大箱子】嗨，我是签了统一合同的“分类大箱子 / 文件夹”！
 * 我和单个商品签了同一份 CatalogNode 合同，肚子里只用一个大口袋 List<CatalogNode> 混装苹果和小箱子。
 * “装东西 add / 拿出来 remove”只属于箱子，不硬塞进总合同，免得逼着一颗苹果去实现“往苹果里塞东西”。
 */
public class Category implements CatalogNode {
    private final String name;
    // 组合模式最爽的口袋：既能装苹果（Product），也能装更小的箱子（Category），一视同仁！
    private final List<CatalogNode> children = new ArrayList<>();

    public Category(String name) {
        this.name = Objects.requireNonNull(name, "name must not be null");
    }

    // 往箱子里塞进一个子节点（可以是单件商品，也可以是整个子分类箱）
    public void add(CatalogNode child) {
        Objects.requireNonNull(child, "child must not be null");
        // 防死循环保命检查：绝不能把箱子“自己塞进自己肚子里”，否则一调 count() 会无限转圈把程序直接卡爆！
        if (child == this) {
            throw new IllegalArgumentException("category cannot contain itself");
        }
        children.add(child);
    }

    public void remove(CatalogNode child) {
        children.remove(child);
    }

    // 【辅助代码，先不用细看】返回只读子列表，防止外面绕过 add() 乱塞
    public List<CatalogNode> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int count() {
        // 从 0 开始累加箱子里的全部商品件数
        int total = 0;
        // 挨个点名口袋里的每一个孩子（既可能是苹果，也可能是小箱子）
        for (CatalogNode child : children) {
            // ★★★ 组合模式最神奇的一句代码：根本不用写 instanceof 猜 child 是苹果还是小箱子！★★★
            // 如果 child 是苹果，它直接回 1；如果 child 是小箱子，它会自动打开自己继续往下数，不管套 10 层都能算清！
            total += child.count();
        }
        // 把这整棵子树汇总好的商品总数交上去
        return total;
    }

    @Override
    public double totalPrice() {
        // 从 0.0 开始累加整箱货的总价钱
        double total = 0.0;
        // 同样一视同仁地遍历口袋里的所有孩子
        for (CatalogNode child : children) {
            // 一句代码通吃：苹果直接报单价，小箱子自动递归把里面所有宝贝的价钱汇总回来！
            total += child.totalPrice();
        }
        // 返回这整个大箱子（含全部子箱子）的总价值
        return total;
    }
}
