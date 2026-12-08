package com.designpatterns.fromzero.structural.p13_composite.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是每天累得头昏眼花的“手工盘点统计员”！
 * 因为苹果（Product）和箱子（Category）没签统一合同，我连参数都不敢写具体类型，只能写成万能 Object——
 * 每次数件数、算总价，甚至以后再加个“算总重量”“打印目录树”，都得把下面那套丑陋的
 * “先 instanceof 认脸 -> 再分别翻 products 和 subCategories 两个抽屉”原样重抄一遍！
 */
public class LegacyCatalogStatsService {

    // 笨办法 1：数一共有多少件商品（只能收 Object，再靠 instanceof 猜来猜去）
    public int countWithTypeBranching(Object node) {
        // 痛点第 1 关：传进来的东西只能是 Object，万一有人手滑塞进一串乱码字符串，写代码时根本发现不了，运行了才炸！
        if (node instanceof Product) {
            // 认出来是单个苹果，记 1 件
            return 1;
        }
        if (node instanceof Category category) {
            // 认出来是箱子，先数它“单品抽屉”里的苹果数
            int count = category.getProducts().size();
            // 再挨个打开“子箱子抽屉”里套着的小箱子，自己调自己（递归）往下数；如果粗心忘了这个循环，子箱子里的货就全漏算了！
            for (Category sub : category.getSubCategories()) {
                count += countWithTypeBranching(sub);
            }
            return count;
        }
        // 遇到既不是苹果也不是箱子的怪东西，运行到这儿才会当场报错！
        throw new IllegalArgumentException("无法统一处理的节点类型: " + node);
    }

    // 笨办法 2：算总价钱（换个统计维度，又得把上面那套认脸 + 翻双抽屉的苦力代码重新抄一遍！）
    public double totalPriceWithTypeBranching(Object node) {
        // 先猜是不是单个苹果
        if (node instanceof Product product) {
            // 单个苹果直接返回它的标价
            return product.getPrice();
        }
        // 再猜是不是分类大箱子
        if (node instanceof Category category) {
            double total = 0.0;
            // 先把“单品抽屉”里所有商品价格加起来
            for (Product product : category.getProducts()) {
                total += product.getPrice();
            }
            // 再翻“子箱子抽屉”，一个个小箱子递归把价钱加回来
            for (Category sub : category.getSubCategories()) {
                total += totalPriceWithTypeBranching(sub);
            }
            return total;
        }
        // 同样：传错类型只能等到运行时才炸锅
        throw new IllegalArgumentException("无法统一处理的节点类型: " + node);
    }
}
