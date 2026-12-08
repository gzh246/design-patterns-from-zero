package com.designpatterns.fromzero.behavioral.p24_visitor;

import com.designpatterns.fromzero.behavioral.p24_visitor.after.PhysicalProduct;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.PriceVisitor;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.Product;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.ProductVisitor;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.ServiceProduct;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.ShippingVisitor;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.VirtualProduct;
import com.designpatterns.fromzero.behavioral.p24_visitor.before.NaiveProductOperationService;
import com.designpatterns.fromzero.behavioral.p24_visitor.before.NaiveProductOperationService.PhysicalItem;
import com.designpatterns.fromzero.behavioral.p24_visitor.before.NaiveProductOperationService.ServiceItem;
import com.designpatterns.fromzero.behavioral.p24_visitor.before.NaiveProductOperationService.VirtualItem;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 【角色自我介绍：访问者模式（体检医生上门）的“考官测试间”】
 *
 * 这个测试类会演两场小剧场：
 * 1. 第 1 场（Before 反例）：看粗心的 instanceof 链条怎么悄悄把 240 元家政保洁算成 0 元；
 * 2. 第 2 场（After 正例）：让实物、虚拟、服务三位小朋友坐在购物车教室里，
 *       依次请进“算价医生”“算运费医生”以及临时新请来的“财务对账医生”，
 *       亲眼见证：每多请一位医生，三个商品小朋友连一根汗毛（一行代码）都不用改！
 */
class VisitorProductTest {

    /**
     * 实验 1（旧版 instanceof 漏分支事故）：验证 ServiceItem 被静默跳过算成 0 元。
     */
    @Test
    void before_instanceofCascadeQuietlySkipsServiceProduct() {
        // ① 准备场景：请出只会用 if-else instanceof 猜类型的旧服务
        NaiveProductOperationService service = new NaiveProductOperationService();

        // ② 触发操作 & ③ 断言验证：
        //    机械键盘（实物）算对了 120 元，年卡会员（虚拟）算对了 99 元，
        //    但家政保洁（每小时 80 元 × 3 小时，本该 240 元）因为漏了分支竟静悄悄算成了 0.0 元！
        assertEquals(120.0, service.calcPrice(new PhysicalItem("机械键盘", 120.0, 1.5)));
        assertEquals(99.0, service.calcPrice(new VirtualItem("年卡会员", 99.0)));
        assertEquals(0.0, service.calcPrice(new ServiceItem("家政保洁", 80.0, 3)));
    }

    /**
     * 实验 2（体检医生轮流上门）：验证两步精准配对（先按商品类型拐一次，再按操作类型拐一次）一个不漏，而且加新医生不用改商品类。
     */
    @Test
    void after_doubleDispatchRoutesAllProductsAndAllowsAddingOperationsWithoutTouchingProducts() {
        // ① 准备场景：把实物（键盘 120 元、1.5 公斤）、虚拟（年卡 100 元打八折）、服务（保洁 80 元 × 3 小时）
        //    三位小朋友统一排好队，坐进购物车教室里（全都穿着 Product 统一校服）
        List<Product> cart = List.of(
                new PhysicalProduct("机械键盘", 120.0, 1.5),
                new VirtualProduct("年卡会员", 100.0, 0.8),
                new ServiceProduct("家政保洁", 80.0, 3)
        );

        // ② 第 1 位医生上门 —— 算价医生：
        //    每个小朋友依次 accept(priceVisitor) → 举名牌喊 visit(this)，
        //    总价精准算出：120（键盘）+ 80（八折年卡）+ 240（3 小时保洁）= 440.0 元！
        PriceVisitor priceVisitor = new PriceVisitor();
        for (Product product : cart) {
            product.accept(priceVisitor);
        }
        assertEquals(440.0, priceVisitor.getTotalPrice());

        // ③ 第 2 位医生上门 —— 算运费医生：
        //    还是同一个购物车教室，这次换运费医生挨个查，只有 1.5 公斤键盘收 1.5 × 5 = 7.5 元，其余为 0
        ShippingVisitor shippingVisitor = new ShippingVisitor();
        for (Product product : cart) {
            product.accept(shippingVisitor);
        }
        assertEquals(7.5, shippingVisitor.getTotalShipping());

        // ④ 临时新请第 3 位医生 —— “财务对账医生”：
        //    注意看！我们完全没有碰那三个商品类，只现场新写了一位实现 ProductVisitor 的对账医生，
        //    而且编译器会盯着我们把 3 页体检表全写齐，一个都少不了！
        List<String> lines = new ArrayList<>();
        ProductVisitor reportVisitor = new ProductVisitor() {
            @Override
            public void visit(PhysicalProduct p) {
                // 实物商品的对账格式
                lines.add("PHYSICAL:" + p.getName() + ":" + p.getUnitPrice());
            }

            @Override
            public void visit(VirtualProduct p) {
                // 虚拟商品的对账格式（面值乘以折扣）
                lines.add("VIRTUAL:" + p.getName() + ":" + (p.getFaceValue() * p.getDiscountRate()));
            }

            @Override
            public void visit(ServiceProduct p) {
                // 服务商品的对账格式（时薪乘以小时数）
                lines.add("SERVICE:" + p.getName() + ":" + (p.getHourlyRate() * p.getHours()));
            }
        };

        // ⑤ 让新请来的对账医生同样走一遍 accept 流程，检验三行对账明细全齐、丝毫不差！
        for (Product product : cart) {
            product.accept(reportVisitor);
        }
        assertEquals(List.of(
                "PHYSICAL:机械键盘:120.0",
                "VIRTUAL:年卡会员:80.0",
                "SERVICE:家政保洁:240.0"
        ), lines);
    }
}
