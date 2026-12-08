package com.designpatterns.fromzero.behavioral.p22_iterator.before;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 【角色自我介绍：没有导游时的“旧版笨报表”（Before 反例）】
 *
 * 想象一下，如果不给仓库配统一的“点名册导游”，会发生什么惨案？
 * 超市里有三种仓库：数组仓库（LegacyProduct[]）、清单仓库（List）和分类树仓库（LegacyCategory）。
 * 因为它们没有统一的逛法，统计员只好硬着头皮手写三段完全不一样的循环代码：
 * 结果写到第 3 段“分类树”时，统计员偷懒把上面清单的单层 for 循环复制粘贴过来，
 * 彻底忘了往下面的子分类树枝里钻！结果本来有 12,000 件在售商品，硬生生少算了 4,000 件，只报出 8,000 件！
 */
public class LegacyProductReport {

    /** 旧版商品小卡片：记录编号、名称和是否有货。 */
    public record LegacyProduct(String sku, String name, boolean inStock) {
    }

    /** 旧版分类树枝：既能挂直接商品，也能挂子分类树枝（但没有配专属导游）。 */
    public static class LegacyCategory {
        /** 分类名称。 */
        private final String name;
        /** 直接挂在这一层树枝上的商品。 */
        private final List<LegacyProduct> products = new ArrayList<>();
        /** 这层树枝下面藏着的子分类树枝。 */
        private final List<LegacyCategory> subCategories = new ArrayList<>();

        public LegacyCategory(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void addProduct(LegacyProduct product) {
            products.add(product);
        }

        public void addSubCategory(LegacyCategory subCategory) {
            subCategories.add(subCategory);
        }

        public List<LegacyProduct> getProducts() {
            return Collections.unmodifiableList(products);
        }

        public List<LegacyCategory> getSubCategories() {
            return Collections.unmodifiableList(subCategories);
        }
    }

    /**
     * 旧版数货方法：被迫同时接收三种长得完全不一样的仓库，手写三套不同的循环，极易漏算！
     */
    public int countInStock(LegacyProduct[] arrayCatalog,
                            List<LegacyProduct> listCatalog,
                            LegacyCategory rootCategory) {
        // 准备计数器，准备把三个仓库里的在售商品全加在一起
        int count = 0;

        // 第 1 套写法（数组仓库）：只能数着下标 i 从 0 走到 length - 1
        for (int i = 0; i < arrayCatalog.length; i++) {
            LegacyProduct p = arrayCatalog[i];
            if (p.inStock()) {
                count++;
            }
        }

        // 第 2 套写法（List 清单仓库）：换成了 size() 和 get(i)
        for (int i = 0; i < listCatalog.size(); i++) {
            LegacyProduct p = listCatalog.get(i);
            if (p.inStock()) {
                count++;
            }
        }

        // 第 3 套写法（翻车事故现场！）：
        // 统计员直接把上面第 2 套单层循环复制过来，只数了树根最外层的 topLevelProducts，
        // 压根没去逛 rootCategory.getSubCategories() 里藏着的子分类，4,000 件货直接凭空消失！
        List<LegacyProduct> topLevelProducts = rootCategory.getProducts();
        for (int i = 0; i < topLevelProducts.size(); i++) {
            LegacyProduct p = topLevelProducts.get(i);
            if (p.inStock()) {
                count++;
            }
        }

        return count;
    }
}
