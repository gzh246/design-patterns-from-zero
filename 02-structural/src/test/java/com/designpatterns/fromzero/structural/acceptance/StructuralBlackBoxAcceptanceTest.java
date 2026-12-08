package com.designpatterns.fromzero.structural.acceptance;

import com.designpatterns.fromzero.structural.p08_adapter.after.OrderDispatchService;
import com.designpatterns.fromzero.structural.p08_adapter.after.SfShipping;
import com.designpatterns.fromzero.structural.p08_adapter.after.Shipping;
import com.designpatterns.fromzero.structural.p08_adapter.after.SunxindaAdapter;
import com.designpatterns.fromzero.structural.p08_adapter.after.SunxindaClient;
import com.designpatterns.fromzero.structural.p09_decorator.after.EmailDecorator;
import com.designpatterns.fromzero.structural.p09_decorator.after.Notifier;
import com.designpatterns.fromzero.structural.p09_decorator.after.NotifierDecorator;
import com.designpatterns.fromzero.structural.p09_decorator.after.PushDecorator;
import com.designpatterns.fromzero.structural.p09_decorator.after.SmsNotifier;
import com.designpatterns.fromzero.structural.p09_decorator.before.CombinatoricNotifierSelector;
import com.designpatterns.fromzero.structural.p10_proxy.after.AuditLogger;
import com.designpatterns.fromzero.structural.p10_proxy.after.AuthContext;
import com.designpatterns.fromzero.structural.p10_proxy.after.AuthLogHandler;
import com.designpatterns.fromzero.structural.p10_proxy.after.NoPermissionException;
import com.designpatterns.fromzero.structural.p10_proxy.after.OrderService;
import com.designpatterns.fromzero.structural.p10_proxy.after.OrderServiceImpl;
import com.designpatterns.fromzero.structural.p10_proxy.after.OrderServiceProxy;
import com.designpatterns.fromzero.structural.p10_proxy.after.UserPrincipal;
import com.designpatterns.fromzero.structural.p10_proxy.after.UserService;
import com.designpatterns.fromzero.structural.p10_proxy.after.UserServiceImpl;
import com.designpatterns.fromzero.structural.p11_facade.after.InventoryService;
import com.designpatterns.fromzero.structural.p11_facade.after.OrderFacade;
import com.designpatterns.fromzero.structural.p11_facade.after.OrderReceipt;
import com.designpatterns.fromzero.structural.p11_facade.after.PaymentService;
import com.designpatterns.fromzero.structural.p11_facade.after.PointsService;
import com.designpatterns.fromzero.structural.p11_facade.after.ShippingService;
import com.designpatterns.fromzero.structural.p11_facade.before.ManualOrderCaller;
import com.designpatterns.fromzero.structural.p12_bridge.after.AlipayChannel;
import com.designpatterns.fromzero.structural.p12_bridge.after.InstallmentPayment;
import com.designpatterns.fromzero.structural.p12_bridge.after.InstantPayment;
import com.designpatterns.fromzero.structural.p12_bridge.after.PayChannel;
import com.designpatterns.fromzero.structural.p12_bridge.after.Payment;
import com.designpatterns.fromzero.structural.p12_bridge.after.PreAuthPayment;
import com.designpatterns.fromzero.structural.p12_bridge.after.WechatChannel;
import com.designpatterns.fromzero.structural.p12_bridge.before.LegacyPaymentRouter;
import com.designpatterns.fromzero.structural.p13_composite.after.CatalogNode;
import com.designpatterns.fromzero.structural.p13_composite.after.Category;
import com.designpatterns.fromzero.structural.p13_composite.after.Product;
import com.designpatterns.fromzero.structural.p13_composite.before.LegacyCatalogStatsService;
import com.designpatterns.fromzero.structural.p14_flyweight.after.DeliveryMarker;
import com.designpatterns.fromzero.structural.p14_flyweight.after.IconFactory;
import com.designpatterns.fromzero.structural.p14_flyweight.after.MarkerIcon;
import com.designpatterns.fromzero.structural.p14_flyweight.before.OrderMarker;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StructuralBlackBoxAcceptanceTest {

    @Test
    void p08Adapter_translatesThirdPartyLogisticsWithoutChangingCallers() {
        var legacyDispatcher = new com.designpatterns.fromzero.structural.p08_adapter.before.OrderDispatchService();
        var legacyClient = new com.designpatterns.fromzero.structural.p08_adapter.before.SunxindaClient();
        assertThrows(UnsupportedOperationException.class,
                () -> legacyDispatcher.dispatch(legacyClient, "北京市海淀区", 1.5));

        OrderDispatchService dispatcher = new OrderDispatchService();
        assertTrue(dispatcher.dispatch(new SfShipping(), "北京市海淀区", 1.5).startsWith("SF-"));
        Shipping adapted = new SunxindaAdapter(new SunxindaClient());
        assertTrue(dispatcher.dispatch(adapted, "北京市海淀区", 1.5).startsWith("SXD-"));
    }

    @Test
    void p09Decorator_stacksChannelsDynamicallyInAnyOrder() {
        List<String> beforeLog = new ArrayList<>();
        CombinatoricNotifierSelector selector = new CombinatoricNotifierSelector(beforeLog);
        assertThrows(UnsupportedOperationException.class,
                () -> selector.select(Set.of("SMS", "WEWORK")));

        List<String> orderA = new ArrayList<>();
        Notifier stackA = new PushDecorator(new EmailDecorator(new SmsNotifier(orderA), orderA), orderA);
        stackA.send("PAY_OK");
        assertEquals(List.of("SMS:PAY_OK", "EMAIL:PAY_OK", "PUSH:PAY_OK"), orderA);

        List<String> orderB = new ArrayList<>();
        Notifier stackB = new EmailDecorator(new PushDecorator(new SmsNotifier(orderB), orderB), orderB);
        stackB.send("PAY_OK");
        assertEquals(List.of("SMS:PAY_OK", "PUSH:PAY_OK", "EMAIL:PAY_OK"), orderB);

        // 动态追加企业微信通知层
        List<String> orderC = new ArrayList<>();
        Notifier wework = new NotifierDecorator(new SmsNotifier(orderC)) {
            @Override
            public void send(String message) {
                super.send(message);
                orderC.add("WEWORK:" + message);
            }
        };
        wework.send("VIP_ORDER");
        assertEquals(List.of("SMS:VIP_ORDER", "WEWORK:VIP_ORDER"), orderC);
    }

    @Test
    void p10Proxy_enforcesStaticAndDynamicAuthAndAuditAcrossServices() {
        var unprotected = new com.designpatterns.fromzero.structural.p10_proxy.before.OrderServiceImpl(Set.of("ORD-1"));
        unprotected.deleteOrder("ORD-1");
        assertFalse(unprotected.containsOrder("ORD-1"));

        AuthContext auth = new AuthContext();
        AuditLogger logger = new AuditLogger();

        // 静态代理拦截
        OrderService staticProxy = new OrderServiceProxy(new OrderServiceImpl(Set.of("ORD-1")), auth, logger);
        auth.setCurrentUser(null);
        assertThrows(NoPermissionException.class, () -> staticProxy.deleteOrder("ORD-1"));
        assertTrue(staticProxy.containsOrder("ORD-1"));

        // JDK 动态代理复用同一 AuthLogHandler 拦截多个服务接口
        OrderService dynamicOrder = AuthLogHandler.createProxy(
                new OrderServiceImpl(Set.of("ORD-2")), OrderService.class, auth, logger);
        UserService dynamicUser = AuthLogHandler.createProxy(
                new UserServiceImpl(), UserService.class, auth, logger);
        assertTrue(Proxy.isProxyClass(dynamicOrder.getClass()));
        assertTrue(Proxy.isProxyClass(dynamicUser.getClass()));

        auth.setCurrentUser(new UserPrincipal("staff", false));
        assertTrue(dynamicOrder.containsOrder("ORD-2")); // 只读查询放行
        assertThrows(NoPermissionException.class, () -> dynamicOrder.deleteOrder("ORD-2"));
        assertThrows(NoPermissionException.class, () -> dynamicUser.lockUser("U-1"));
        assertFalse(dynamicUser.isLocked("U-1"));

        auth.setCurrentUser(new UserPrincipal("admin", true));
        dynamicOrder.deleteOrder("ORD-2");
        dynamicUser.lockUser("U-1");
        assertFalse(dynamicOrder.containsOrder("ORD-2"));
        assertTrue(dynamicUser.isLocked("U-1"));
        assertTrue(logger.getLogs().stream().anyMatch(l -> l.contains("DENIED") && l.contains("ANONYMOUS")));
        assertTrue(logger.getLogs().stream().anyMatch(l -> l.contains("ALLOWED") && l.contains("UserService.lockUser")));
    }

    @Test
    void p11Facade_orchestratesOrderSubsystemsAndUnlocksStockOnFailure() {
        List<String> beforeTrace = new ArrayList<>();
        var invBefore = new com.designpatterns.fromzero.structural.p11_facade.before.InventoryService(
                Map.of("SKU-1", 5), beforeTrace);
        var payBefore = new com.designpatterns.fromzero.structural.p11_facade.before.PaymentService(beforeTrace);
        var shipBefore = new com.designpatterns.fromzero.structural.p11_facade.before.ShippingService(payBefore, beforeTrace);
        var ptsBefore = new com.designpatterns.fromzero.structural.p11_facade.before.PointsService(beforeTrace);
        assertThrows(IllegalStateException.class, () -> new ManualOrderCaller().placeOrderMisordered(
                invBefore, payBefore, shipBefore, ptsBefore, "ORD-B1", "U-1", "SKU-1", 1, 99.0, "北京"));

        List<String> afterTrace = new ArrayList<>();
        InventoryService inv = new InventoryService(Map.of("SKU-1", 5), afterTrace);
        PaymentService pay = new PaymentService(afterTrace);
        ShippingService ship = new ShippingService(pay, afterTrace);
        PointsService pts = new PointsService(afterTrace);
        OrderFacade facade = new OrderFacade(inv, pay, ship, pts);

        OrderReceipt receipt = facade.placeOrder("ORD-F1", "U-1", "SKU-1", 2, 150.0, "成都");
        assertEquals(3, inv.getAvailableStock("SKU-1"));
        assertEquals(150, receipt.grantedPoints());
        assertEquals("SHIP-ORD-F1", receipt.trackingNo());

        assertThrows(IllegalArgumentException.class,
                () -> facade.placeOrder("ORD-F2", "U-1", "SKU-1", 2, -5.0, "成都"));
        assertEquals(3, inv.getAvailableStock("SKU-1"));
    }

    @Test
    void p12Bridge_extendsChannelsAndPaymentModesIndependently() {
        LegacyPaymentRouter legacyRouter = new LegacyPaymentRouter();
        assertThrows(UnsupportedOperationException.class, () -> legacyRouter.resolve("INSTANT", "UNIONPAY"));
        assertThrows(UnsupportedOperationException.class, () -> legacyRouter.resolve("BIOMETRIC", "ALIPAY"));

        PayChannel unionPay = new PayChannel() {
            @Override
            public String channelCode() {
                return "UNIONPAY";
            }

            @Override
            public String transfer(String orderId, double amount) {
                return "UNIONPAY_TRANSFER(" + orderId + ", " + String.format("%.2f", amount) + ")";
            }
        };

        Payment biometricMode = new Payment(unionPay) {
            @Override
            public List<String> pay(String orderId, double amount) {
                return List.of("BIOMETRIC:" + channel.transfer(orderId, amount));
            }
        };

        assertEquals(List.of("BIOMETRIC:UNIONPAY_TRANSFER(ORD-B1, 120.00)"), biometricMode.pay("ORD-B1", 120.0));
        assertEquals(3, new InstallmentPayment(unionPay, 3).pay("ORD-B2", 300.0).size());
        assertEquals(1, new InstantPayment(new AlipayChannel()).pay("ORD-B3", 50.0).size());
        assertEquals(2, new PreAuthPayment(new WechatChannel()).pay("ORD-B4", 200.0).size());
    }

    @Test
    void p13Composite_computesNestedCatalogUniformly() {
        LegacyCatalogStatsService legacyStats = new LegacyCatalogStatsService();
        assertThrows(IllegalArgumentException.class, () -> legacyStats.countWithTypeBranching(123));

        Category root = new Category("商城");
        Category digital = new Category("数码");
        digital.add(new Product("相机", 3000.0));
        digital.add(new Product("镜头", 2000.0));
        root.add(digital);
        root.add(new Product("帆布包", 100.0));

        CatalogNode node = root;
        assertEquals(3, node.count());
        assertEquals(5100.0, node.totalPrice(), 0.001);
    }

    @Test
    void p14Flyweight_reusesIntrinsicIconsAcrossThousandsOfMarkers() {
        Set<byte[]> legacyArrays = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int i = 0; i < 500; i++) {
            legacyArrays.add(new OrderMarker(30.0, 120.0, i % 2 == 0 ? "ARRIVED" : "DELIVERING").getIconImage());
        }
        assertEquals(500, legacyArrays.size());

        Set<MarkerIcon> sharedIcons = Collections.newSetFromMap(new IdentityHashMap<>());
        DeliveryMarker first = new DeliveryMarker(30.0, 120.0, IconFactory.getIcon("ARRIVED"));
        DeliveryMarker second = new DeliveryMarker(31.0, 121.0, IconFactory.getIcon("ARRIVED"));
        assertSame(first.icon(), second.icon());

        for (int i = 0; i < 1000; i++) {
            sharedIcons.add(new DeliveryMarker(30.0 + i * 0.001, 120.0,
                    IconFactory.getIcon(i % 2 == 0 ? "ARRIVED" : "DELIVERING")).icon());
        }
        assertEquals(2, sharedIcons.size());
    }
}
