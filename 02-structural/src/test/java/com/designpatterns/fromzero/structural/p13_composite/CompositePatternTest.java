package com.designpatterns.fromzero.structural.p13_composite;

import com.designpatterns.fromzero.structural.p13_composite.after.CatalogNode;
import com.designpatterns.fromzero.structural.p13_composite.after.Category;
import com.designpatterns.fromzero.structural.p13_composite.after.Product;
import com.designpatterns.fromzero.structural.p13_composite.before.LegacyCatalogStatsService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 【故事剧场 · 组合模式】“苹果和箱子各玩各的、靠 instanceof 乱猜” vs “文件夹套文件签同一份合同、一句递归全算完”！
 * 下面 2 场戏带你亲眼看懂：组合模式怎么让多层嵌套目录树的盘点丝滑得像施了魔法一样！
 */
class CompositePatternTest {

    /**
     * 【第 1 场戏 · 事故现场】旧箱子被迫拆成两个抽屉，外部统计只能收 Object，失去编译期安全检查！
     */
    @Test
    void before_productAndCategoryCannotBeHandledThroughOneUniformInterface() {
        // 搭“手机”小箱子，只能调用 addProduct 往单品抽屉里塞两部手机
        var phone = new com.designpatterns.fromzero.structural.p13_composite.before.Category("手机");
        phone.addProduct(new com.designpatterns.fromzero.structural.p13_composite.before.Product("旗舰手机", 4999.0));
        phone.addProduct(new com.designpatterns.fromzero.structural.p13_composite.before.Product("老人机", 299.0));

        // 搭“电器”大箱子，塞子箱子得换喊 addSubCategory，塞吹风机又得换喊 addProduct，麻烦死了！
        var electronics = new com.designpatterns.fromzero.structural.p13_composite.before.Category("电器");
        electronics.addSubCategory(phone);
        electronics.addProduct(new com.designpatterns.fromzero.structural.p13_composite.before.Product("吹风机", 199.0));

        LegacyCatalogStatsService stats = new LegacyCatalogStatsService();

        // 靠丑陋的 instanceof 分叉虽然勉强算出 3 件货、总价 5497 元（0.001 是允许的小数计算误差）……
        assertEquals(3, stats.countWithTypeBranching(electronics));
        assertEquals(5497.0, stats.totalPriceWithTypeBranching(electronics), 0.001);

        // ……但因为参数退化成了什么都能接的 Object，有人误塞一句“非法字符串”，写代码时不报错，运行了才当场爆炸！
        assertThrows(IllegalArgumentException.class, () -> stats.countWithTypeBranching("非法字符串节点"));
    }

    /**
     * 【第 2 场戏 · 拆雷成功】单品和多层大箱子签同一份 CatalogNode 合同，一句代码穿透任意层级！
     */
    @Test
    void after_catalogNodeComputesRecursiveCountAndPriceUniformly() {
        // 第 3 层（最里层小箱子）：智能手机箱里装两部手机
        Category smartPhone = new Category("智能手机");
        smartPhone.add(new Product("旗舰机 Pro", 5999.0));
        smartPhone.add(new Product("性价比手机", 1999.0));

        // 第 2 层（中层箱子）：手机箱用同一个 add()，同时装进“智能手机”小箱子和“老人机”单品！
        Category phone = new Category("手机");
        phone.add(smartPhone);
        phone.add(new Product("老人机", 299.0));

        // 第 1 层（顶层大箱子）：电器箱装进“手机”箱子和“吹风机”单品
        Category electronics = new Category("电器");
        electronics.add(phone);
        electronics.add(new Product("吹风机", 199.0));

        // 桌面上单独放一本单品书，看看它能不能跟多层大箱子一视同仁！
        Product singleBook = new Product("设计模式实战", 89.0);

        // 见证组合魔法：单品书、2 层小箱子、3 层大箱子全签了 CatalogNode 合同，直接排排坐进同一个 List！
        List<CatalogNode> nodes = List.of(singleBook, smartPhone, electronics);

        // 考官验货 1（单个苹果/单品书）：直接到达递归终点，回 1 件、89 元
        assertEquals(1, nodes.get(0).count());
        assertEquals(89.0, nodes.get(0).totalPrice(), 0.001);

        // 考官验货 2（智能手机箱子）：2 件手机，5999 + 1999 = 7998 元
        assertEquals(2, nodes.get(1).count());
        assertEquals(7998.0, nodes.get(1).totalPrice(), 0.001);

        // 考官验货 3（电器 3 层大箱子）：自动一层层打开子箱子递归汇总，精准算出 4 件、8496 元！
        assertEquals(4, nodes.get(2).count());
        assertEquals(8496.0, nodes.get(2).totalPrice(), 0.001);

        // 彩蛋验货（随时拆箱）：把整个“手机”子箱移走后，“电器”箱实时刷新为只剩 1 件吹风机、199 元！
        electronics.remove(phone);
        assertEquals(1, electronics.count());
        assertEquals(199.0, electronics.totalPrice(), 0.001);
    }
}
