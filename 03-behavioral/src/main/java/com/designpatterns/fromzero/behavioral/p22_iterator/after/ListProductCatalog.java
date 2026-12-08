package com.designpatterns.fromzero.behavioral.p22_iterator.after;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * 【角色自我介绍：写在清单上的“List 仓库”】
 * 这个仓库把商品一条条记在清单里，直接复用清单自带的标准导游（iterator()），
 * 并且构造时把清单塑封成只读副本，外面改不动，逛起来安全又省心！
 */
public class ListProductCatalog implements CatalogCollection {

    private final List<Product> products;

    public ListProductCatalog(List<Product> products) {
        // 复制成只读清单，防止外部偷偷改动
        this.products = List.copyOf(Objects.requireNonNull(products, "products must not be null"));
    }

    /** 直接派出清单自带的标准导游，对外同样只暴露 hasNext() / next()。 */
    @Override
    public Iterator<Product> iterator() {
        return products.iterator();
    }
}
