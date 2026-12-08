package com.designpatterns.fromzero.behavioral.p22_iterator.after;

import java.util.ArrayList;
import java.util.List;

/**
 * 【角色自我介绍：轻松数商品的“报表统计员”】
 *
 * 以前统计员特别苦命：面对数组、清单、分类树三种仓库，得背三套完全不同的找货方法。
 * 现在有了统一的导游协议（CatalogCollection），统计员压根不用管仓库里面是排成一排、
 * 写在清单上，还是挂在多层大树上——反正每个仓库都会派出一位统一的导游，统计员只管一路点名数数！
 */
public class ProductReportService {

    /**
     * 统计一堆不同仓库里，一共有多少件“正在卖（有货）”的商品。
     */
    public int countInStock(List<CatalogCollection> catalogs) {
        // 准备一个小计数器，从 0 开始往上加
        int count = 0;
        // 挨个走进每一个商品仓库（可能是数组仓库、清单仓库，也可能是分类树仓库）
        for (CatalogCollection catalog : catalogs) {
            // 迭代器最神奇的地方就在这一行！
            // 不管里面藏的是数组、List 还是多层分类树，一句 for-each 全都能一视同仁地逛完；
            // 背后就是自动调用：请导游(iterator) → 问还有吗(hasNext) → 拿下一个(next)。
            for (Product product : catalog) {
                // 只要这件商品有货在卖，计数器就加 1
                if (product.inStock()) {
                    count++;
                }
            }
        }
        // 把最终数出来的总件数交上去
        return count;
    }

    /**
     * 把任意一种仓库里的全部商品，挨个收进一个普通的 List 篮子里带走。
     */
    public List<Product> collectAll(CatalogCollection catalog) {
        // 准备一个空篮子用来装收集到的商品
        List<Product> result = new ArrayList<>();
        // 照样请导游带路，每遇到一件商品就放进篮子里
        for (Product product : catalog) {
            result.add(product);
        }
        return result;
    }
}
