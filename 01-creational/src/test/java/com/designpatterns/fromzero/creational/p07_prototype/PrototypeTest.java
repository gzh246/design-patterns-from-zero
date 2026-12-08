package com.designpatterns.fromzero.creational.p07_prototype;

import com.designpatterns.fromzero.creational.p07_prototype.after.CouponRule;
import com.designpatterns.fromzero.creational.p07_prototype.after.DeepCoupon;
import com.designpatterns.fromzero.creational.p07_prototype.before.ShallowCoupon;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * 【教学演习场 #07】原型模式（浅拷贝 vs 深拷贝）的 2 场对照实验。
 *
 * 第 1 场抓“只抄门牌号”浅拷贝现行：明明只改了 2 号券的商品范围，母版券和 1 号券全被连坐改坏；
 * 第 2 场检验“连屋子带小册子全部重盖”的两种深拷贝绝招：不管是列表还是嵌套规则对象，各改各的、井水不犯河水！
 */
class PrototypeTest {

    // ==================== 第 1 场戏：抓浅拷贝现行（改 1 张券的商品列表，3 张券全串味！） ====================
    @Test
    void before_shallowCloneSharesApplicableSkuIdsListAndCorruptsTemplate() {
        // ① 布置舞台：准备一张满减 20 元的大促母版券，原本只给 A 商品使用
        List<String> templateSkus = new ArrayList<>();
        templateSkus.add("SKU-A");
        ShallowCoupon template = new ShallowCoupon("PROMO-TEMPLATE", 20.0, templateSkus);

        // ② 开演：用浅拷贝 clone() 从母版复印出两张新券
        // 先复印第 1 张活动券，改名叫 COUPON-1、面额改成 30 元
        ShallowCoupon coupon1 = template.clone();
        coupon1.setCouponCode("COUPON-1");
        coupon1.setDiscountAmount(30.0);

        // 再复印第 2 张活动券，改名叫 COUPON-2、面额改成 50 元
        ShallowCoupon coupon2 = template.clone();
        coupon2.setCouponCode("COUPON-2");
        coupon2.setDiscountAmount(50.0);

        // 运营同学只想把 coupon2 的适用商品清空并改成 B 商品——
        // 殊不知浅拷贝只抄了门牌号，其实 template、coupon1、coupon2 全指着同一间商品屋！
        coupon2.getApplicableSkuIds().clear();
        coupon2.getApplicableSkuIds().add("SKU-B");

        // ③ 抓现行验货：
        // assertSame 查内存门牌号：果然！母版券和 coupon2 指向完完全全同一间屋子（同一个 List）！
        assertSame(template.getApplicableSkuIds(), coupon2.getApplicableSkuIds());
        // 结果惨案发生：母版券和无辜的 coupon1 适用商品全被偷偷换成了 B 商品！
        assertEquals(List.of("SKU-B"), template.getApplicableSkuIds());
        assertEquals(List.of("SKU-B"), coupon1.getApplicableSkuIds());
        // 对比看基本类型 double：20 / 30 / 50 各自独立没串味，这也正是浅拷贝最迷惑人的地方！
        assertEquals(20.0, template.getDiscountAmount());
        assertEquals(30.0, coupon1.getDiscountAmount());
        assertEquals(50.0, coupon2.getDiscountAmount());
    }

    // ==================== 第 2 场戏：好代码大体检（两种深拷贝绝招，列表与嵌套小册子 100% 隔离！） ====================
    @Test
    void after_deepCopyIsolatesApplicableSkuIdsAndNestedRule() {
        // ① 布置舞台：准备一张深拷贝母版券（减 20 元、限 A 商品、门槛小册子写着“满 100 元可用，有效期 7 天”）
        DeepCoupon template = new DeepCoupon(
                "PROMO-TEMPLATE",
                20.0,
                List.of("SKU-A"),
                new CouponRule(100.0, 7)
        );

        // ② 开演第 1 招（拷贝构造深拷贝 deepCopy）：
        // 复印出 copyByCtor，大胆把它的商品换成 B 商品、门槛改成满 200 元，看会不会影响到母版券！
        DeepCoupon copyByCtor = template.deepCopy();
        copyByCtor.setCouponCode("COUPON-1");
        copyByCtor.setDiscountAmount(30.0);
        copyByCtor.getApplicableSkuIds().clear();
        copyByCtor.getApplicableSkuIds().add("SKU-B");
        copyByCtor.getRule().setMinSpend(200.0);

        // ② 开演第 2 招（序列化深拷贝 deepCopyViaSerialization）：
        // 复印出 copyBySerialization，往清单加一个 C 商品、把有效期改成 30 天！
        DeepCoupon copyBySerialization = template.deepCopyViaSerialization();
        copyBySerialization.setCouponCode("COUPON-2");
        copyBySerialization.getApplicableSkuIds().add("SKU-C");
        copyBySerialization.getRule().setValidDays(30);

        // ③ 验货第 1 关（查门牌号）：assertNotSame 证明商品清单和嵌套小册子全都是不同地址的独立新屋子！
        assertNotSame(template.getApplicableSkuIds(), copyByCtor.getApplicableSkuIds());
        assertNotSame(template.getApplicableSkuIds(), copyBySerialization.getApplicableSkuIds());
        assertNotSame(template.getRule(), copyByCtor.getRule());
        assertNotSame(template.getRule(), copyBySerialization.getRule());

        // ③ 验货第 2 关（查屋里内容）：母版券原封不动（还是 A 商品、满 100、7 天），一尘不染！
        assertEquals(List.of("SKU-A"), template.getApplicableSkuIds());
        assertEquals(100.0, template.getRule().getMinSpend());
        assertEquals(7, template.getRule().getValidDays());

        // 验货副本 1：保留了自己的改动（B 商品、满 200）
        assertEquals(List.of("SKU-B"), copyByCtor.getApplicableSkuIds());
        assertEquals(200.0, copyByCtor.getRule().getMinSpend());

        // 验货副本 2：保留了自己的改动（A 和 C 两种商品、有效期 30 天），三张券彻底各过各的！
        assertEquals(List.of("SKU-A", "SKU-C"), copyBySerialization.getApplicableSkuIds());
        assertEquals(30, copyBySerialization.getRule().getValidDays());
    }
}
