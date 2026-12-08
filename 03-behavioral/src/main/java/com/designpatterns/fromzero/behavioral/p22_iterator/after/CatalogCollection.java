package com.designpatterns.fromzero.behavioral.p22_iterator.after;

import java.util.Iterator;

/**
 * 【角色自我介绍：所有商品仓库的“统一导游预约台”（迭代器模式的核心接口）】
 * 不管仓库里面是排成一排的数组、清单还是多层分类树，只要实现我，就能派出一位统一导游（Iterator）：
 * 外面只管问“还有下一个吗（hasNext）”、“把下一个给我（next）”，或者直接写 for-each 循环！
 */
public interface CatalogCollection extends Iterable<Product> {

    /**
     * 请出一位专属的点名册导游，从第一个商品开始依次带我们看遍整个仓库。
     */
    @Override
    Iterator<Product> iterator();
}
