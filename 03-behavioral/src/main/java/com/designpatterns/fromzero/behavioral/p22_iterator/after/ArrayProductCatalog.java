package com.designpatterns.fromzero.behavioral.p22_iterator.after;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 【角色自我介绍：排成一横排的“数组仓库”】
 *
 * 这个仓库把所有商品整整齐齐地放进一个固定长度的数组（Product[]）里，
 * 就像小朋友排成一列纵队，从 0 号位置一直排到最后一位。
 *
 * 为了让外面的人不用关心“下标从几开始、什么时候算越界”，
 * 仓库自己配了一位专属导游（ArrayIterator），由导游拿着小旗子一步一步往前点名！
 */
public class ArrayProductCatalog implements CatalogCollection {

    /** 仓库内部藏好的商品数组，外面看不到也摸不着。 */
    private final Product[] products;

    public ArrayProductCatalog(Product[] products) {
        Objects.requireNonNull(products, "products must not be null");
        // 复制一份存好，免得外面改原数组影响仓库
        this.products = products.clone();
    }

    /**
     * 每当有人要逛这个仓库，就派一位崭新的数组导游出发，从 0 号位开始点名。
     */
    @Override
    public Iterator<Product> iterator() {
        return new ArrayIterator(products);
    }

    /**
     * 【数组仓库的专属点名册导游】
     *
     * 它把“用下标 index 从 0 一步步数到末尾”的脏活累活全包了下来。
     * 外面报表服务只管不停问导游 hasNext() 和 next()，
     * 哪天这个仓库偷偷把数组换成别的存储结构，外面的代码连一个字都不用改！
     */
    private static final class ArrayIterator implements Iterator<Product> {
        /** 导游手里拿着的这份商品队列。 */
        private final Product[] array;
        /** 导游小手指当前指到的位置，一开始指着最前面的 0 号商品。 */
        private int index = 0;

        private ArrayIterator(Product[] array) {
            this.array = array;
        }

        @Override
        public boolean hasNext() {
            // 只要手指还没指到队伍末尾之外，就说明还有下一个商品
            return index < array.length;
        }

        @Override
        public Product next() {
            // 队伍已经点完名还硬要下一个，导游立刻报错拦住
            if (!hasNext()) {
                throw new NoSuchElementException("No more products in ArrayProductCatalog");
            }
            // 递出当前商品，顺手把手指往后挪一格
            return array[index++];
        }
    }
}
