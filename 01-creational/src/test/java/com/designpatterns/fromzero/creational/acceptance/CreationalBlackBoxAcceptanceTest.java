package com.designpatterns.fromzero.creational.acceptance;

import com.designpatterns.fromzero.creational.p03_singleton.after.DclConnectionPool;
import com.designpatterns.fromzero.creational.p03_singleton.after.EnumConnectionPool;
import com.designpatterns.fromzero.creational.p03_singleton.after.HolderConnectionPool;
import com.designpatterns.fromzero.creational.p03_singleton.before.NaiveConnectionPool;
import com.designpatterns.fromzero.creational.p04a_simple_factory.after.PaymentFactory;
import com.designpatterns.fromzero.creational.p04a_simple_factory.after.UnifiedPaymentOperations;
import com.designpatterns.fromzero.creational.p04a_simple_factory.before.ScatteredPaymentService;
import com.designpatterns.fromzero.creational.p04b_factory_method.after.DigitalRmbFactory;
import com.designpatterns.fromzero.creational.p04b_factory_method.after.PayFactory;
import com.designpatterns.fromzero.creational.p04b_factory_method.after.PayService;
import com.designpatterns.fromzero.creational.p04b_factory_method.after.PaymentDispatcher;
import com.designpatterns.fromzero.creational.p04b_factory_method.before.RigidSimpleFactory;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.DarkThemeFactory;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.LightThemeFactory;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.ThemePageRenderer;
import com.designpatterns.fromzero.creational.p05_abstract_factory.before.IndependentFactoryPage;
import com.designpatterns.fromzero.creational.p06_builder.after.Order;
import com.designpatterns.fromzero.creational.p06_builder.before.TelescopicOrder;
import com.designpatterns.fromzero.creational.p07_prototype.after.CouponRule;
import com.designpatterns.fromzero.creational.p07_prototype.after.DeepCoupon;
import com.designpatterns.fromzero.creational.p07_prototype.before.ShallowCoupon;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreationalBlackBoxAcceptanceTest {

    @Test
    void p03Singleton_concurrentRaceReproducedInBeforeAndPreventedInAfter() throws Exception {
        NaiveConnectionPool.resetForTest();
        ExecutorService racePool = Executors.newFixedThreadPool(2);
        try {
            CyclicBarrier barrier = new CyclicBarrier(2);
            NaiveConnectionPool.setBeforeCreateHook(() -> {
                try {
                    barrier.await(5, TimeUnit.SECONDS);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            Future<NaiveConnectionPool> f1 = racePool.submit(NaiveConnectionPool::getInstance);
            Future<NaiveConnectionPool> f2 = racePool.submit(NaiveConnectionPool::getInstance);

            NaiveConnectionPool first = f1.get(5, TimeUnit.SECONDS);
            NaiveConnectionPool second = f2.get(5, TimeUnit.SECONDS);
            assertNotSame(first, second);
            assertTrue(NaiveConnectionPool.getCreatedInstanceCount() >= 2);
            assertTrue(NaiveConnectionPool.getTotalConnectionsOpened() > 50);
        } finally {
            NaiveConnectionPool.resetForTest();
            racePool.shutdownNow();
        }

        int workers = 24;
        ExecutorService executor = Executors.newFixedThreadPool(workers);
        CountDownLatch gate = new CountDownLatch(1);
        try {
            Set<DclConnectionPool> dclSet = Collections.synchronizedSet(new HashSet<>());
            Set<HolderConnectionPool> holderSet = Collections.synchronizedSet(new HashSet<>());
            Set<EnumConnectionPool> enumSet = Collections.synchronizedSet(new HashSet<>());
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < workers; i++) {
                futures.add(executor.submit(() -> {
                    gate.await();
                    dclSet.add(DclConnectionPool.getInstance());
                    holderSet.add(HolderConnectionPool.getInstance());
                    enumSet.add(EnumConnectionPool.INSTANCE);
                    return null;
                }));
            }
            gate.countDown();
            for (Future<?> f : futures) {
                f.get(5, TimeUnit.SECONDS);
            }
            assertEquals(1, dclSet.size());
            assertEquals(1, holderSet.size());
            assertEquals(1, enumSet.size());
            assertEquals(50, EnumConnectionPool.INSTANCE.getConnections().size());

            // 序列化与反射防线验证
            assertSame(DclConnectionPool.getInstance(), roundTrip(DclConnectionPool.getInstance()));
            assertSame(HolderConnectionPool.getInstance(), roundTrip(HolderConnectionPool.getInstance()));
            assertSame(EnumConnectionPool.INSTANCE, roundTrip(EnumConnectionPool.INSTANCE));

            Constructor<DclConnectionPool> dclCtor = DclConnectionPool.class.getDeclaredConstructor();
            dclCtor.setAccessible(true);
            assertThrows(InvocationTargetException.class, dclCtor::newInstance);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void p04SimpleFactoryAndFactoryMethod_contractsHold() {
        ScatteredPaymentService scattered = new ScatteredPaymentService();
        assertEquals("DIGITAL_RMB_PAY:66.0", scattered.checkout("digital_rmb", 66.0));
        assertThrows(IllegalArgumentException.class, () -> scattered.refund("digital_rmb", 66.0));

        UnifiedPaymentOperations unified = new UnifiedPaymentOperations();
        assertEquals("DIGITAL_RMB_REFUND:66.0", unified.refund("digital_rmb", 66.0));
        assertThrows(IllegalArgumentException.class, () -> PaymentFactory.create("apple_pay"));

        assertThrows(IllegalArgumentException.class, () -> RigidSimpleFactory.create("apple_pay"));

        PaymentDispatcher dispatcher = PaymentDispatcher.withDefaultDomesticFactories();
        dispatcher.register(new DigitalRmbFactory());
        assertEquals("DIGITAL_RMB:88.0", dispatcher.pay("digital_rmb", 88.0));

        dispatcher.register(new PayFactory() {
            @Override
            public String payType() {
                return "apple_pay";
            }

            @Override
            public PayService create() {
                return new PayService() {
                    @Override
                    public String pay(double amount) {
                        return "APPLE_PAY:" + amount;
                    }

                    @Override
                    public String channelName() {
                        return "apple_pay";
                    }
                };
            }
        });
        assertEquals("APPLE_PAY:188.0", dispatcher.pay("apple_pay", 188.0));
    }

    @Test
    void p05AbstractFactory_preventsCrossThemeMismatch() {
        IndependentFactoryPage mixed = new IndependentFactoryPage("dark", "dark", "light");
        assertFalse(mixed.isCohesiveTheme());

        ThemePageRenderer renderer = new ThemePageRenderer();
        ThemePageRenderer.RenderedPage dark = renderer.renderPage(new DarkThemeFactory());
        ThemePageRenderer.RenderedPage light = renderer.renderPage(new LightThemeFactory());
        assertTrue(dark.isCohesiveTheme());
        assertEquals("dark", dark.button().theme());
        assertEquals("dark", dark.dialog().theme());
        assertTrue(light.isCohesiveTheme());
        assertEquals("light", light.input().theme());
    }

    @Test
    void p06Builder_rejectsInvalidFieldsAndProtectsImmutability() {
        TelescopicOrder legacy = new TelescopicOrder(
                5, 90012, 50, "李四", "地址", "13900000000",
                List.of("SKU-1"), "SF", 0L, 0.0, 0.0, null, false, false, false, null
        );
        assertEquals(90012, legacy.getStock());
        assertTrue(legacy.allowsCheckoutByMistakenStock());

        List<String> items = new ArrayList<>(List.of("SKU-1"));
        Order built = Order.builder()
                .productId(90012)
                .stock(5)
                .quantity(2)
                .buyerName("李四")
                .phone("13900000000")
                .address("上海市浦东新区")
                .items(items)
                .needInvoice(true)
                .invoiceTitle("个人")
                .build();
        items.add("SKU-INJECTED");
        assertEquals(List.of("SKU-1"), built.getItems());
        assertThrows(UnsupportedOperationException.class, () -> built.getItems().add("HACK"));

        // 超卖拦截
        assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .productId(90012)
                .stock(5)
                .quantity(6)
                .buyerName("李四")
                .phone("13900000000")
                .address("上海市浦东新区")
                .items(List.of("SKU-1"))
                .build());

        // 缺少收货人拦截
        assertThrows(IllegalArgumentException.class, () -> Order.builder()
                .productId(90012)
                .stock(5)
                .quantity(1)
                .phone("13900000000")
                .address("上海市浦东新区")
                .items(List.of("SKU-1"))
                .build());
    }

    @Test
    void p07Prototype_deepCopyIsolatesMutableListsAndNestedRules() {
        ShallowCoupon shallowTemplate = new ShallowCoupon("TPL", 10.0, new ArrayList<>(List.of("SKU-A")));
        ShallowCoupon shallowCopy = shallowTemplate.clone();
        shallowCopy.getApplicableSkuIds().add("SKU-B");
        assertEquals(List.of("SKU-A", "SKU-B"), shallowTemplate.getApplicableSkuIds());

        DeepCoupon deepTemplate = new DeepCoupon("TPL", 10.0, List.of("SKU-A"), new CouponRule(100.0, 7));
        DeepCoupon copy1 = deepTemplate.deepCopy();
        DeepCoupon copy2 = deepTemplate.deepCopyViaSerialization();

        copy1.getApplicableSkuIds().add("SKU-B");
        copy1.getRule().setMinSpend(300.0);
        copy2.getApplicableSkuIds().clear();
        copy2.getRule().setValidDays(14);

        assertEquals(List.of("SKU-A"), deepTemplate.getApplicableSkuIds());
        assertEquals(100.0, deepTemplate.getRule().getMinSpend());
        assertEquals(7, deepTemplate.getRule().getValidDays());
        assertEquals(List.of("SKU-A", "SKU-B"), copy1.getApplicableSkuIds());
        assertEquals(List.of(), copy2.getApplicableSkuIds());
    }

    @SuppressWarnings("unchecked")
    private static <T> T roundTrip(T value) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(value);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            return (T) ois.readObject();
        }
    }
}
