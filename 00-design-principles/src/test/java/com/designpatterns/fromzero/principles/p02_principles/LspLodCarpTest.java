package com.designpatterns.fromzero.principles.p02_principles;

import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.DiscountCoupon;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.PooledConnectionProvider;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.Coupon;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.InflationCoupon;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.Order;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.OrderCheckout;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.OrderShippingInspector;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.UserAccount;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.UserDao;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【后三大设计原则对比实验室】带你亲眼看懂里氏替换、迪米特法则、合成复用这三个原则。
 * 每个原则都先现场复现一次“改造前（before）有多坑”，再展示“改造后（after）有多稳”！
 */
class LspLodCarpTest {

    // ==================== 1. 里氏替换原则：儿子替爸爸上场，绝对不能砸了爸爸的规矩 ====================

    @Test
    void before_inflationCouponBreaksLspAndIncreasesUserBalanceTo120() {
        // 【事故现场】假装来了一位钱包里有 100 元的顾客
        UserAccount user = new UserAccount(100.0);
        // 顾客手握一张直减 50 元的膨胀券（它硬继承了 Coupon，冒充折扣券儿子混了进来）
        Coupon inflationCoupon = new InflationCoupon(50.0);
        // 请出毫无防备的老实收银台
        OrderCheckout checkout = new OrderCheckout();

        // 顾客拿 50 元膨胀券去买一件 30 元的商品，收银台照常按 Coupon 爸爸的规矩结账
        double finalPrice = checkout.placeOrder(user, inflationCoupon, 30.0);

        // 惨剧发生了！30 - 50 直接算出了 -20.0 元（打破了爸爸绝不为负的承诺！）
        assertEquals(-20.0, finalPrice, 0.001);
        // 扣负款负负得正：顾客钱包不但一分没少，反而从 100 元倒涨成了 120 元，商家血亏！
        assertEquals(120.0, user.getBalance(), 0.001);
    }

    @Test
    void after_inflationCouponRespectsPriceContractAndKeepsBalance100() {
        // 【改造后】换上加了防盗门的安全钱包（初始余额 100 元）
        com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.UserAccount user =
                new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.UserAccount(100.0);
        // 膨胀券不再乱认折扣券当爸爸，而是独立签了 PriceCalculator 合同、严守 >= 0 底线
        com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.InflationCoupon inflationCoupon =
                new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.InflationCoupon(50.0);
        // 请出新版安全收银台
        com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.OrderCheckout checkout =
                new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.OrderCheckout();

        // 同样用 50 元膨胀券去买 30 元商品
        double finalPrice = checkout.placeOrder(user, inflationCoupon, 30.0);

        // 验货 1：实付金额稳稳托底在 0.0 元（最多免单，绝不会算出负数）
        assertEquals(0.0, finalPrice, 0.001);
        // 验货 2：顾客钱包稳稳留在 100.0 元，一分钱资损都没有！
        assertEquals(100.0, user.getBalance(), 0.001);

        // 顺手再换成 8 折折扣券买一件 30 元商品，看看大家能不能自由互换：
        double discounted = checkout.placeOrder(user, new DiscountCoupon(0.8), 30.0);
        // 30 * 0.8 = 24.0 元，准确无误
        assertEquals(24.0, discounted, 0.001);
        // 钱包从 100.0 元扣掉 24.0 元，正好剩下 76.0 元！
        assertEquals(76.0, user.getBalance(), 0.001);
    }

    // ==================== 2. 迪米特法则：别跨好几层去掏别人肚子里的东西 ====================

    @Test
    void before_lodExposesDeepChainAndMutableInternalItemList() {
        // 【改造前】造一笔层层套娃的老订单：订单 -> 用户 -> 地址 -> 城市("杭州")，商品买了一把"键盘"
        Order order = new Order(
                new Order.User(new Order.Address(new Order.City("杭州"))),
                List.of("键盘")
        );
        // 请出那个爱连翻四层口袋的查件员
        OrderShippingInspector inspector = new OrderShippingInspector();

        // 查件员被迫顺着 order.getUser().getAddress().getCity().getName() 翻了四层才拿到"杭州"
        assertEquals("杭州", inspector.resolveCityName(order));

        // 更吓人的是封装彻底失守：外人调 getItems() 拿到了清单原件，随手一个 clear() 就把订单商品全删光了！
        order.getItems().clear();
        // 果然订单里空空如也，键盘不翼而飞！
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    void after_lodEncapsulatesShippingCityAndProtectsItemList() {
        // 【改造后】造一笔学会“自己保护家底”的新版订单，同样寄往"杭州"、买了"键盘"
        com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.Order order =
                new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.Order(
                        new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.Order.User(
                                new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.Order.Address(
                                        new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.Order.City("杭州"))),
                        List.of("键盘")
                );

        // 现在查收货城市只需要礼貌问直接朋友 Order 一句 getShippingCity()，再也不翻四层口袋！
        assertEquals("杭州", order.getShippingCity());
        // 外人还想偷偷调 clear() 破坏清单？因为拿到的是“只读复印件”，立刻抛异常把坏手拍回去！
        assertThrows(UnsupportedOperationException.class, () -> order.getItems().clear());

        // 想往订单里加商品？必须老老实实走正门调用 order.addItem("鼠标")
        order.addItem("鼠标");
        // 检查商品清单：原来的"键盘"和新加的"鼠标"齐齐整整，既安全又可控！
        assertEquals(List.of("键盘", "鼠标"), order.getItems());
    }

    // ==================== 3. 合成复用原则：能“手里拿着小助手（组合）”，就别硬生生继承 ====================

    @Test
    void before_carpInheritanceLeaksBaseDaoPoolControlsOntoUserDao() {
        // 【改造前】UserDao 为了图省事拿连接，强行 extends 认了 BaseDao 当爸爸
        UserDao userDao = new UserDao();

        // 查 7 号用户虽然能拼出结果，但连接源被死绑在爸爸的 STATIC_POOL_CONN 上
        assertEquals("STATIC_POOL_CONN:user-7", userDao.findUsernameById(7L));
        // 最危险的副作用来了：外人居然能在普通查用户对象上直接按下危险的“重置连接池”按钮！
        userDao.resetConnectionPool();
        // 连接池真的被莫名其妙重置了 1 次——这就是乱用继承“背上不该背的包袱”的铁证！
        assertEquals(1, userDao.getPoolResetCount());
    }

    @Test
    void after_carpUsesCompositionToSwapConnectionProvidersCleanly() {
        // 【改造后】不再继承 BaseDao，而是给 UserDao 配一个专门递连接的小助手（PooledConnectionProvider）
        // 生产环境递进主连接池，UserDao 身上干干净净，压根没有重置连接池这种危险按钮
        com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.UserDao prodDao =
                new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.UserDao(
                        new PooledConnectionProvider("PRIMARY_POOL"));
        // 用生产连接池小助手顺利查出 7 号用户
        assertEquals("PRIMARY_POOL_CONN:user-7", prodDao.findUsernameById(7L));

        // 写测试就更爽了！随手传一句箭头函数 () -> "TEST_MEM_CONN" 当测试假助手，一秒切走连接源
        com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.UserDao testDao =
                new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.UserDao(
                        () -> "TEST_MEM_CONN");
        // 老代码一行没改，立刻用测试连接查出 7 号用户，组合就是这么灵活！
        assertEquals("TEST_MEM_CONN:user-7", testDao.findUsernameById(7L));
    }
}
