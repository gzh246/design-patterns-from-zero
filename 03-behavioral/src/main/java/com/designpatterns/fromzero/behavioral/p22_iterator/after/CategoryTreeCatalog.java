package com.designpatterns.fromzero.behavioral.p22_iterator.after;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 【角色自我介绍：挂满多层树枝的“分类树仓库”】
 *
 * 这棵树里，“全部商品”下面有“数码家电”，“数码家电”下面又有“手机”，层层嵌套。
 * 如果让外面算报表的人自己去爬树，稍微一走神就会漏掉底下几层树枝里的商品！
 * 所以分类树仓库专门配了一位会爬树的导游（CategoryTreeIterator）：
 * 爬树找路这么复杂的活全由导游在内部悄悄干完，外面的人依然只需要轻松问
 * “还有下一个吗（hasNext）？”和“给我下一个（next）！”。
 */
public class CategoryTreeCatalog implements CatalogCollection {

    /** 整棵商品分类大树的树根（起点，比如“全部商品”）。 */
    private final CategoryNode root;

    /**
     * 只要把大树的树根交给仓库，仓库就能带人逛遍整棵树。
     */
    public CategoryTreeCatalog(CategoryNode root) {
        this.root = Objects.requireNonNull(root, "root must not be null");
    }

    /**
     * 派出一位会顺着树枝一路往下找的“爬树导游”。
     */
    @Override
    public Iterator<Product> iterator() {
        return new CategoryTreeIterator(root);
    }

    /**
     * 【分类树的专属爬树导游】
     * 随身带一叠“待逛树枝小纸条”，按“先顺着一根树枝逛到底，再回头逛下一根”的路线走，
     * 保证最深处的子分类一个都不漏，彻底杜绝反例里漏算 4,000 件商品的事故。
     */
    private static final class CategoryTreeIterator implements Iterator<Product> {
        // 【辅助代码，先不用细看】待逛树枝小纸条堆（最新压上去的在最顶上，下次最先抽出来逛）
        private final Deque<CategoryNode> pendingNodes = new ArrayDeque<>();
        private Iterator<Product> currentProducts = Collections.emptyIterator();

        /**
         * 导游刚上岗：先把树根写进第一张小纸条放进叠叠乐，然后立刻摸到第一个有商品的地方待命。
         */
        private CategoryTreeIterator(CategoryNode root) {
            // 第一站一定是树根
            pendingNodes.push(root);
            // 如果树根自己上面没挂商品（只有子分类），就提前帮它翻到真正有商品的那根树枝
            advanceToNextNonEmpty();
        }

        /**
         * 内部“接力找货”动作：只要当前树枝的商品看完了，而且还有没逛完的树枝纸条，就继续抽下一张！
         */
        private void advanceToNextNonEmpty() {
            // 当前树枝已经没有下一个商品，但小纸条还没抽空 → 继续抽下一根树枝接力
            while (!currentProducts.hasNext() && !pendingNodes.isEmpty()) {
                // 从叠叠乐最顶上抽出一张树枝纸条，准备逛这根树枝
                CategoryNode node = pendingNodes.pop();
                // 把这根树枝下面的子分类也写成小纸条压进去；
                // 注意要“倒着放”：先放最后一个子分类、最后放第 1 个子分类，
                // 这样第 1 个子分类就会压在最顶上，下次抽纸条时就能按原本的顺序先逛第 1 个！
                List<CategoryNode> subs = node.getSubCategories();
                for (int i = subs.size() - 1; i >= 0; i--) {
                    pendingNodes.push(subs.get(i));
                }
                // 切换到当前树枝自带的商品清单导游
                currentProducts = node.getProducts().iterator();
            }
        }

        /**
         * 回答外面：“整棵大树里还有没点过名的商品吗？”
         */
        @Override
        public boolean hasNext() {
            // 先确保导游已经自动跳过那些“空树枝”，站到有商品的树枝前面
            advanceToNextNonEmpty();
            // 看看当前树枝还有没有下一个商品
            return currentProducts.hasNext();
        }

        /**
         * 回答外面：“把下一个商品递给我！”
         */
        @Override
        public Product next() {
            // 整棵树全都逛完还硬要下一个？导游同样立刻亮红牌报错
            if (!hasNext()) {
                throw new NoSuchElementException("No more products in CategoryTreeCatalog");
            }
            // 从当前树枝的商品导游手里取出下一件商品交出去
            return currentProducts.next();
        }
    }
}
