package com.designpatterns.fromzero.modern21;

import com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic.ClassicPhysical;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic.ClassicPriceVisitor;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic.ClassicService;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic.ClassicShippingVisitor;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic.ClassicVirtual;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern.Physical;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern.Product;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern.ProductOperations;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern.Service;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern.Virtual;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【教学对照测试 3：传统访问者“接力传球” vs Java 21 铁锁接口 + 数据卡片 + 拆盒 switch】
 * 这个小剧场请出书本、VIP 会员卡、上门安装 3 件商品，让老派访问者和 Java 21 新写法同台比试：
 * 看看扔掉绕脑的 accept/visit 之后，算总价、算运费、加新小票功能是不是又短又准！
 */
class ModernVisitorSealedTest {

    @Test
    void sealedRecordExhaustiveSwitch_matchesClassicVisitorWithoutDoubleDispatch() {
        // 第 1 幕：把一模一样的 3 件商品（50元2公斤的书、99元VIP、80元/小时干3小时的安装服务）各做两份
        // 上排：老派商品对象（每个类写了二三十行，还必须带 accept 传球方法）
        ClassicPhysical cPhysical = new ClassicPhysical("SKU-BOOK", 50.0, 2.0);
        ClassicVirtual cVirtual = new ClassicVirtual("SKU-VIP", 99.0);
        ClassicService cService = new ClassicService("SKU-INSTALL", 80.0, 3);

        // 下排：Java 21 铁锁接口（sealed）+ 一行写完的 record 数据小卡片（纯纯的数据，零传球样板）
        Product mPhysical = new Physical("SKU-BOOK", 50.0, 2.0);
        Product mVirtual = new Virtual("SKU-VIP", 99.0);
        Product mService = new Service("SKU-INSTALL", 80.0, 3);

        // 老写法还得把两位“算账员”（算总价访问者、算运费访问者）分别 new 出来才能干活
        ClassicPriceVisitor priceVisitor = new ClassicPriceVisitor();
        ClassicShippingVisitor shippingVisitor = new ClassicShippingVisitor();

        // 第 2 幕（比试算总价）：左边是绕两道弯的 accept(priceVisitor)，右边是 Java 21 一眼拆盒的 switch！
        // 核对实体书（50 + 2×2 = 54 元）、虚拟 VIP（99 元）、上门安装（80×3 = 240 元），两套写法一分不差
        assertEquals(cPhysical.accept(priceVisitor), ProductOperations.calcPrice(mPhysical), 0.001);
        assertEquals(cVirtual.accept(priceVisitor), ProductOperations.calcPrice(mVirtual), 0.001);
        assertEquals(cService.accept(priceVisitor), ProductOperations.calcPrice(mService), 0.001);

        // 第 3 幕（比试算运费）：实体书按重量算 2×3=6 元不够起步价，统一按最低 8 元算；
        // 虚拟会员卡和上门安装服务都不发快递，运费全都是 0 元，新老结果再次完全相等！
        assertEquals(cPhysical.accept(shippingVisitor), ProductOperations.calcShipping(mPhysical), 0.001);
        assertEquals(cVirtual.accept(shippingVisitor), ProductOperations.calcShipping(mVirtual), 0.001);
        assertEquals(cService.accept(shippingVisitor), ProductOperations.calcShipping(mService), 0.001);

        // 第 4 幕（加新功能有多爽）：新需求要“打印结算小票”，直接加一个 formatSettlementLine 方法搞定！
        // 完全不用像老写法那样再建第三个 Visitor 类，而且故意不写 default 兜底，以后加新商品编译器会自动报警
        assertTrue(ProductOperations.formatSettlementLine(mPhysical).startsWith("PHYSICAL[SKU-BOOK"));
        assertTrue(ProductOperations.formatSettlementLine(mVirtual).startsWith("VIRTUAL[SKU-VIP"));
        assertTrue(ProductOperations.formatSettlementLine(mService).startsWith("SERVICE[SKU-INSTALL"));
    }
}
