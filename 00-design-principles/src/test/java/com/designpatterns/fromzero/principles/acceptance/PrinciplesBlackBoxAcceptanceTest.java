package com.designpatterns.fromzero.principles.acceptance;

import com.designpatterns.fromzero.principles.p01_opening.after.AlipayMethod;
import com.designpatterns.fromzero.principles.p01_opening.after.HuabeiMethod;
import com.designpatterns.fromzero.principles.p01_opening.after.PaymentMethod;
import com.designpatterns.fromzero.principles.p01_opening.after.PaymentProcessor;
import com.designpatterns.fromzero.principles.p01_opening.after.PaymentReceipt;
import com.designpatterns.fromzero.principles.p01_opening.after.PaymentRequest;
import com.designpatterns.fromzero.principles.p01_opening.after.UnionPayMethod;
import com.designpatterns.fromzero.principles.p01_opening.after.WechatPayMethod;
import com.designpatterns.fromzero.principles.p01_opening.before.MonolithicPaymentProcessor;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.DiscountCoupon;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.PooledConnectionProvider;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.Coupon;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.InflationCoupon;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.Order;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.OrderCheckout;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.OrderShippingInspector;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.UserAccount;
import com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before.UserDao;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.ApiToMemoryPipeline;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.CouponPricingService;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.CouponStrategy;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.EmailService;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.FixedCoupon;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.InMemoryOrderDao;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.NewUserCoupon;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.OrderDao;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.OrderService;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.PercentCoupon;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.UserAccountService;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.UserReportService;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before.ApiDataPipeline;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before.CouponCalculator;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before.UserService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrinciplesBlackBoxAcceptanceTest {

    @Test
    void p01Opening_beforeFailsForUnregisteredPayLaterWhileAfterExtendsCleanly() {
        MonolithicPaymentProcessor before = new MonolithicPaymentProcessor();
        assertTrue(before.processPayment("ALIPAY", "ORD-A1", 100.0, false).contains("ALIPAY_PAID:ORD-A1"));
        assertThrows(UnsupportedOperationException.class,
                () -> before.processPayment("PAY_LATER", "ORD-A2", 199.0, false));

        PaymentProcessor after = new PaymentProcessor(List.of(
                new AlipayMethod(),
                new WechatPayMethod(),
                new UnionPayMethod(),
                new HuabeiMethod()
        ));

        // 校验核心骨架对非法参数的统一拒绝
        assertThrows(IllegalArgumentException.class,
                () -> after.pay(new PaymentRequest("ALIPAY", " ", 100.0, false)));
        assertThrows(IllegalArgumentException.class,
                () -> after.pay(new PaymentRequest("ALIPAY", "ORD-A3", -1.0, false)));
        assertThrows(UnsupportedOperationException.class,
                () -> after.pay(new PaymentRequest("UNKNOWN", "ORD-A4", 100.0, false)));

        // 动态注册“先用后付”新渠道，零修改已有核心类
        after.register(new PaymentMethod() {
            @Override
            public String channelCode() {
                return "PAY_LATER";
            }

            @Override
            public double executePay(PaymentRequest request) {
                return request.vipUser() ? 0.0 : request.amount() * 0.01;
            }
        });

        PaymentReceipt receipt = after.pay(new PaymentRequest("pay_later", "ORD-A5", 500.0, false));
        assertEquals("PAY_LATER", receipt.channel());
        assertEquals(5.0, receipt.fee(), 0.001);
        assertEquals("PAID", receipt.status());
    }

    @Test
    void p02SrpOcpDipIsp_allFourPrinciplesShowBeforeDefectsAndAfterContracts() {
        // 1. SRP
        UserService legacyUser = new UserService();
        legacyUser.register("bob", "pwd", "bob@shop.test");
        assertEquals(1, legacyUser.getSentEmails().size());

        UserAccountService accountService = new UserAccountService();
        EmailService emailService = new EmailService();
        UserReportService reportService = new UserReportService();
        accountService.register("bob", "pwd");
        assertTrue(emailService.getSentEmails().isEmpty());
        emailService.sendWelcomeEmail("bob@shop.test");
        assertTrue(accountService.login("bob", "pwd"));
        assertEquals("bob", reportService.exportCsv(accountService.registeredUsernames()));

        // 2. OCP
        CouponCalculator legacyCalc = new CouponCalculator();
        assertEquals(200.0, legacyCalc.calculate("tierDiscount", 200.0), 0.001);

        CouponPricingService pricingService = new CouponPricingService();
        assertEquals(80.0, pricingService.applyCoupon(new PercentCoupon(), 100.0), 0.001);
        assertEquals(80.0, pricingService.applyCoupon(new FixedCoupon(), 100.0), 0.001);
        assertEquals(50.0, pricingService.applyCoupon(new NewUserCoupon(), 100.0), 0.001);
        CouponStrategy tierDiscount = amount -> amount >= 200.0 ? amount - 40.0 : amount;
        assertEquals(160.0, pricingService.applyCoupon(tierDiscount, 200.0), 0.001);

        // 3. DIP
        var legacyOrder = new com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before.OrderService();
        legacyOrder.createOrder("ORD-D1");
        assertEquals(List.of("MYSQL:ORD-D1"), legacyOrder.listSavedOrders());

        OrderService inMemOrder = new OrderService(new InMemoryOrderDao());
        inMemOrder.createOrder("ORD-D1");
        assertEquals(List.of("MEM:ORD-D1"), inMemOrder.listSavedOrders());

        List<String> stubStore = new ArrayList<>();
        OrderDao stubDao = new OrderDao() {
            @Override
            public void save(String orderId) {
                stubStore.add("STUB:" + orderId);
            }

            @Override
            public List<String> findAll() {
                return List.copyOf(stubStore);
            }
        };
        OrderService stubOrder = new OrderService(stubDao);
        stubOrder.createOrder("ORD-D2");
        assertEquals(List.of("STUB:ORD-D2"), stubOrder.listSavedOrders());

        // 4. ISP
        ApiDataPipeline fatPipeline = new ApiDataPipeline();
        assertThrows(UnsupportedOperationException.class, fatPipeline::readFromDb);
        assertThrows(UnsupportedOperationException.class, () -> fatPipeline.writeToFile("data"));

        ApiToMemoryPipeline leanPipeline = new ApiToMemoryPipeline();
        assertFalse(leanPipeline.runOnce().isBlank());
    }

    @Test
    void p02LspLodCarp_reproducesInflationCouponBalanceBugAndVerifiesRefactoredContracts() {
        // 5. LSP: 膨胀券资损复现 (30 元商品 - 50 元券 = -20 元 -> 余额从 100 涨到 120)
        UserAccount beforeUser = new UserAccount(100.0);
        Coupon beforeCoupon = new InflationCoupon(50.0);
        double beforePayable = new OrderCheckout().placeOrder(beforeUser, beforeCoupon, 30.0);
        assertEquals(-20.0, beforePayable, 0.001);
        assertEquals(120.0, beforeUser.getBalance(), 0.001);

        var afterUser = new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.UserAccount(100.0);
        var afterCheckout = new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.OrderCheckout();
        var afterInflation = new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.InflationCoupon(50.0);
        double afterPayable = afterCheckout.placeOrder(afterUser, afterInflation, 30.0);
        assertEquals(0.0, afterPayable, 0.001);
        assertEquals(100.0, afterUser.getBalance(), 0.001);

        double discounted = afterCheckout.placeOrder(afterUser, new DiscountCoupon(0.75), 40.0);
        assertEquals(30.0, discounted, 0.001);
        assertEquals(70.0, afterUser.getBalance(), 0.001);

        // 6. LoD
        Order beforeOrder = new Order(new Order.User(new Order.Address(new Order.City("深圳"))), List.of("耳机"));
        assertEquals("深圳", new OrderShippingInspector().resolveCityName(beforeOrder));
        beforeOrder.getItems().clear();
        assertTrue(beforeOrder.getItems().isEmpty());

        var afterOrder = new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.Order(
                new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.Order.User(
                        new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.Order.Address(
                                new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.Order.City("深圳"))),
                List.of("耳机")
        );
        assertEquals("深圳", afterOrder.getShippingCity());
        assertThrows(UnsupportedOperationException.class, () -> afterOrder.getItems().clear());

        // 7. CARP
        UserDao inheritedDao = new UserDao();
        inheritedDao.resetConnectionPool();
        assertEquals(1, inheritedDao.getPoolResetCount());

        var composedDao = new com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after.UserDao(
                new PooledConnectionProvider("BACKUP_POOL")
        );
        assertEquals("BACKUP_POOL_CONN:user-42", composedDao.findUsernameById(42L));
    }
}
