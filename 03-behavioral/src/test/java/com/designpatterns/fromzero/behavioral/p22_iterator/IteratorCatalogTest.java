package com.designpatterns.fromzero.behavioral.p22_iterator;

import com.designpatterns.fromzero.behavioral.p22_iterator.after.ArrayProductCatalog;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.CatalogCollection;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.CategoryNode;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.CategoryTreeCatalog;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.ListProductCatalog;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.Product;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.ProductReportService;
import com.designpatterns.fromzero.behavioral.p22_iterator.before.LegacyProductReport;
import com.designpatterns.fromzero.behavioral.p22_iterator.before.LegacyProductReport.LegacyCategory;
import com.designpatterns.fromzero.behavioral.p22_iterator.before.LegacyProductReport.LegacyProduct;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 【角色自我介绍：迭代器模式（点名册导游）的“考官测试间”】
 *
 * 这个测试类专门用来演两场对比小实验，带你亲眼看见“请导游”和“不请导游”的区别：
 * 1. 第 1 场（Before 反例）：不请导游、让报表自己手写三套循环，结果把分类树底下两层的 4,000 件货全数丢了；
 * 2. 第 2 场（After 正例）：给数组、清单、分类树都配好统一的导游，看报表怎么一句 for-each
 *       稳稳数清全部 12,000 件货，并检查导游点名结束后是不是按规矩报错。
 */
class IteratorCatalogTest {

    /**
     * 实验 1（旧版翻车现场）：证明没有统一导游时，手写三套循环非常容易漏逛子分类。
     */
    @Test
    void before_copiedLoopMissesSubCategoryProductsAndUndercounts4000() {
        // ① 准备场景：一共造 12,000 件有货商品，分别放进三种长得完全不同的旧仓库
        //    第 1 个仓库（数组）：放 4,000 件
        //    第 2 个仓库（List 清单）：放 4,000 件
        LegacyProduct[] arrayCatalog = new LegacyProduct[4000];
        List<LegacyProduct> listCatalog = new ArrayList<>(4000);
        for (int i = 0; i < 4000; i++) {
            // 每一轮同时往数组和清单里各塞 1 件“在售（true）”商品
            arrayCatalog[i] = new LegacyProduct("ARR-" + i, "ArrayItem-" + i, true);
            listCatalog.add(new LegacyProduct("LST-" + i, "ListItem-" + i, true));
        }

        //    第 3 个仓库（分类树）：搭出“全部商品 → 数码家电（2,000 件）→ 手机（2,000 件）”，合起来也是 4,000 件
        LegacyCategory root = new LegacyCategory("全部商品");
        LegacyCategory electronics = new LegacyCategory("数码家电");
        LegacyCategory phones = new LegacyCategory("手机");
        for (int i = 0; i < 2000; i++) {
            // 树根自己不直接放商品，商品全挂在两层子分类树枝底下
            electronics.addProduct(new LegacyProduct("ELC-" + i, "Elec-" + i, true));
            phones.addProduct(new LegacyProduct("PHN-" + i, "Phone-" + i, true));
        }
        // 把“手机”树枝接到“数码家电”下面，再把“数码家电”接到“全部商品”树根下面
        electronics.addSubCategory(phones);
        root.addSubCategory(electronics);

        // ② 触发操作：叫来没有导游帮忙的旧报表，让它挨个数一遍这三个仓库
        int reportedCount = new LegacyProductReport().countInStock(arrayCatalog, listCatalog, root);

        // ③ 断言验证：翻车实锤！本来一共 12,000 件货，旧报表因为抄了单层循环忘了钻子分类，
        //    整棵分类树 4,000 件全漏了，最后只数出 4,000 + 4,000 = 8,000 件！
        assertEquals(8000, reportedCount);
    }

    /**
     * 实验 2（新版请导游）：三种底层完全不同的仓库，统一配好导游后，一句循环一个不漏。
     */
    @Test
    void after_catalogCollectionUnifiesTraversalAcrossArrayListAndTree() {
        // ① 准备场景：照样造 12,000 件商品（数组 4,000 + 清单 4,000 + 两层分类树 4,000）
        Product[] arrayData = new Product[4000];
        List<Product> listData = new ArrayList<>(4000);
        for (int i = 0; i < 4000; i++) {
            // 先把数组和清单里的 8,000 件商品准备好
            arrayData[i] = new Product("ARR-" + i, "ArrayItem-" + i, true, 10.0);
            listData.add(new Product("LST-" + i, "ListItem-" + i, true, 20.0));
        }

        //    再搭出同样深度的三层分类大树：全部商品 → 数码家电 → 手机
        CategoryNode root = new CategoryNode("全部商品");
        CategoryNode electronics = new CategoryNode("数码家电");
        CategoryNode phones = new CategoryNode("手机");
        for (int i = 0; i < 2000; i++) {
            electronics.addProduct(new Product("ELC-" + i, "Elec-" + i, true, 300.0));
            phones.addProduct(new Product("PHN-" + i, "Phone-" + i, true, 2999.0));
        }
        electronics.addSubCategory(phones);
        root.addSubCategory(electronics);

        //    把三种完全不一样的底层仓库，全部套上统一协议 CatalogCollection（各自配好专属导游）
        CatalogCollection arrayCatalog = new ArrayProductCatalog(arrayData);
        CatalogCollection listCatalog = new ListProductCatalog(listData);
        CatalogCollection treeCatalog = new CategoryTreeCatalog(root);

        // ② 触发操作：报表统计员完全不用管它们里面长啥样，统一丢进 List 里让导游逐个带路数数
        ProductReportService reportService = new ProductReportService();
        int totalInStock = reportService.countInStock(List.of(arrayCatalog, listCatalog, treeCatalog));

        // ③ 断言验证：三种仓库合计 12,000 件一个没漏；单独把整棵分类树收集出来也正好是 4,000 件！
        assertEquals(12000, totalInStock);
        assertEquals(4000, reportService.collectAll(treeCatalog).size());

        // ④ 考考导游的底线规矩：把 4,000 件全点完名之后，
        //    如果外面还硬要“下一个（next）”，导游必须立刻报错拦住
        Iterator<Product> arrayIt = arrayCatalog.iterator();
        while (arrayIt.hasNext()) {
            // 只要导游说“还有下一个”，我们就把下一个接过来，直到整支队伍全部走完
            arrayIt.next();
        }
        // 队伍已经空了还硬要下一个 → 确认导游按规矩直接报错
        assertThrows(NoSuchElementException.class, arrayIt::next);
    }
}
