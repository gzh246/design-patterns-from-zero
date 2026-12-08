package com.designpatterns.fromzero.creational.p06_builder;

import com.designpatterns.fromzero.creational.p06_builder.after.Order;
import com.designpatterns.fromzero.creational.p06_builder.before.MutableSetterOrder;
import com.designpatterns.fromzero.creational.p06_builder.before.TelescopicOrder;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【教学演习场 #06】建造者模式的 4 场对照实验。
 *
 * 第 1 场抓“16 参数排长队”的现行：手滑传反商品编号和库存，5 件库存直接超卖 100 单；
 * 第 2 场抓“全靠 setter 填表”的现行：既能溜出半成品，又能被人偷偷往订单里塞免费赠品；
 * 第 3 场看“奶茶点单式 Builder”出厂的封口成品：名字清楚绝不传反，封口后谁也改不动；
 * 第 4 场测试 build() 质检关：缺必填项、超卖、要发票不写抬头，通通当场拦截！
 */
class BuilderTest {

    // ==================== 第 1 场戏：抓 16 参数构造现行（传反两个数字，5 件货竟卖出 100 单！） ====================
    @Test
    void before_telescopic16ArgConstructorSilentlySwapsStockAndProductIdCausingOversell() {
        // ① 布置舞台：一款爆款商品真实编号是 90012，仓库里其实只剩 5 件库存
        int realProductId = 90012;
        int realStock = 5;

        // ② 开演：往 16 个排排坐的参数格里硬塞值，一不留神把库存和商品编号颠倒，还把地址和手机号颠倒！
        TelescopicOrder order = new TelescopicOrder(
                // 【踩雷 1】把 5 件库存误塞进了第 1 格 productId
                realStock,
                // 【踩雷 2】把 90012 商品号误塞进了第 2 格 stock，系统以为仓库有 9 万多件货！
                realProductId,
                // 客人疯狂下单 100 件（仓库明明只有 5 件！）
                100,
                "张三",
                // 【踩雷 3】把街道地址误塞进了 phone 手机号格
                "北京市朝阳区建国路88号",
                // 【踩雷 4】把手机号误塞进了 address 收货地址格
                "13800138000",
                List.of("SKU-90012"),
                "SF",
                0L,
                0.0,
                0.0,
                null,
                // 【踩雷 5】连续三个 boolean（true, false, true），离开源码根本猜不出谁是加急、谁是发票、谁是礼盒！
                true,
                false,
                true,
                null
        );

        // ③ 抓现行验货：编译器一声不吭放行了！
        // 核验 1：订单里的库存竟然错变成了 90012
        assertEquals(90012, order.getStock());
        // 核验 2：按错误库存算，买 100 件居然绿灯放行（严重超卖事故！）
        assertTrue(order.allowsCheckoutByMistakenStock());
        // 核验 3：收货地址栏里躺着一串手机号，快递员彻底蒙圈！
        assertEquals("13800138000", order.getAddress());
    }

    // ==================== 第 2 场戏：抓 setter 裸奔订单现行（既能出半成品，又能偷偷塞免费货！） ====================
    @Test
    void before_setterPatternAllowsHalfBakedAndMutableOrder() {
        // ① 布置 + ② 触发（半成品漏洞）：先 new 出空壳，只填了一个买家姓名，商品和电话都没填！
        MutableSetterOrder order = new MutableSetterOrder();
        order.setBuyerName("张三");

        // ③ 抓现行验货（半成品直接流出来了）：没人拦截，商品列表直接是个空洞洞的 null！
        assertNull(order.getItems());

        // ② 触发（事后偷改漏洞）：就算好不容易补齐 1 件商品和 99 元总价……
        List<String> items = new ArrayList<>();
        items.add("SKU-1");
        order.setItems(items);
        order.setTotalAmount(99.0);
        // 坏人拿到已经建好的订单后，直接调 getItems().add(...) 偷偷往里面塞 1 件白嫖商品！
        order.getItems().add("SKU-FREE-SNEAK");

        // ③ 抓现行验货：仓库发出去 2 件货，账单却还停在 99 元，公司白白亏钱！
        assertEquals(2, order.getItems().size());
        assertEquals(99.0, order.getTotalAmount());
    }

    // ==================== 第 3 场戏：好代码大体检（像点奶茶一样清晰，盖章封口后谁也偷改不了！） ====================
    @Test
    void after_orderBuilderEnforcesNamedFieldsValidationAndImmutability() {
        // ① 布置舞台：准备一张外部可修改的临时购物清单，里面先放 1 件商品
        List<String> sourceItems = new ArrayList<>();
        sourceItems.add("SKU-90012");

        // ② 开演：用 Order.builder() 领草稿纸，像点奶茶一样逐项写明名字，最后点 .build() 质检盖章封口！
        Order order = Order.builder()
                // 写明商品编号与真实库存，绝对不会传反
                .productId(90012)
                .stock(5)
                // 买 3 件（不超过 5 件库存，合规）
                .quantity(3)
                .buyerName("张三")
                // 写明电话和地址，绝对不会写串格
                .phone("13800138000")
                .address("北京市朝阳区建国路88号")
                .items(sourceItems)
                // 写明加急开关，一眼看懂，告别猜灯谜
                .urgent(true)
                // 交给质检关检查，全部合规后出厂封口成品！
                .build();

        // ③ 验货第 1 关（信息精准 + 选填项自动补默认值）：
        // 每项数字与文字严丝合缝，没填配送方式也自动用上了默认 "STANDARD"
        assertEquals(90012, order.getProductId());
        assertEquals(5, order.getStock());
        assertEquals(3, order.getQuantity());
        assertEquals("13800138000", order.getPhone());
        assertEquals("北京市朝阳区建国路88号", order.getAddress());
        assertEquals("STANDARD", order.getShipMethod());

        // ③ 验货第 2 关（塑封防篡改测试！）：
        // 动作 1：外面继续往原来的 sourceItems 里塞新商品，封口好的订单稳如泰山，还是只有 1 件！
        sourceItems.add("SKU-EXTRA");
        assertEquals(1, order.getItems().size());
        // 动作 2：想直接对 order.getItems() 调用 .add(...) 偷塞赠品？当场抛出 UnsupportedOperationException 拒绝！
        assertThrows(UnsupportedOperationException.class, () -> order.getItems().add("SKU-HACK"));
    }

    // ==================== 第 4 场戏：考验 build() 质检关（少填、超卖、漏发票抬头，统统拦死！） ====================
    @Test
    void after_orderBuilderRejectsMissingRequiredFieldsAndOversell() {
        // ① 质检关考验 1（拦截半成品）：故意漏填买家姓名 buyerName 和商品清单 items
        // 验货：build() 质检关立刻吹哨抛出 IllegalArgumentException，坚决不造半成品！
        assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .productId(90012)
                .stock(5)
                .quantity(1)
                .phone("13800138000")
                .address("北京市朝阳区")
                .build());

        // ② 质检关考验 2（死守防超卖红线）：库存明明只有 5 件却想买 100 件
        // 验货：build() 质检关直接报错拦住，且报错信息明确指出“超卖”！
        IllegalArgumentException oversellEx = assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .productId(90012)
                .stock(5)
                .quantity(100)
                .buyerName("张三")
                .phone("13800138000")
                .address("北京市朝阳区")
                .items(List.of("SKU-90012"))
                .build());
        assertTrue(oversellEx.getMessage().contains("超卖"));

        // ③ 质检关考验 3（跨字段联动检查）：勾了“需要开发票 needInvoice(true)”却不填发票抬头
        // 验货：build() 同样当场报错挡在门外，绝不放行残缺订单！
        assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .productId(90012)
                .stock(5)
                .quantity(1)
                .buyerName("张三")
                .phone("13800138000")
                .address("北京市朝阳区")
                .items(List.of("SKU-90012"))
                .needInvoice(true)
                .build());
    }
}
