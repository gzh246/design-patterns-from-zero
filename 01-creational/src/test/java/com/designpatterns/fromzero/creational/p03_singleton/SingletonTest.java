package com.designpatterns.fromzero.creational.p03_singleton;

import com.designpatterns.fromzero.creational.p03_singleton.after.DclConnectionPool;
import com.designpatterns.fromzero.creational.p03_singleton.after.EnumConnectionPool;
import com.designpatterns.fromzero.creational.p03_singleton.after.HolderConnectionPool;
import com.designpatterns.fromzero.creational.p03_singleton.after.StatelessOrderService;
import com.designpatterns.fromzero.creational.p03_singleton.before.NaiveConnectionPool;
import com.designpatterns.fromzero.creational.p03_singleton.before.StatefulOrderService;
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
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【教学演习场 #03】单例模式的 5 场对照实验。
 *
 * 前 2 场抓“反面教材”现行（多线程撞车造出两个池子、公共黑板串号）；
 * 后 3 场给“正确示范”做全套体检（16 人狂冲不撞车、撬门和复印全拦住、无状态服务绝不串号）。
 * 哪怕你从来没写过多线程、反射、序列化，顺着每场戏的注释也能像看动画片一样看懂！
 */
class SingletonTest {

    // ==================== 第 1 场戏：抓坏代码现行（没加锁的连接池被 2 个线程撞爆） ====================
    @Test
    void before_naiveLazyPoolBreaksUnderConcurrencyAndExceeds50Connections() throws Exception {
        NaiveConnectionPool.resetForTest();
        try {
            // 【辅助代码，先不用细看】这里只是模拟 2 个人同一瞬间来抢连接池，专心看下面拿到的对象和连接数就行
            CyclicBarrier bothPassedNullCheck = new CyclicBarrier(2);
            NaiveConnectionPool.setBeforeCreateHook(() -> {
                try {
                    bothPassedNullCheck.await(5, TimeUnit.SECONDS);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            ExecutorService pool = Executors.newFixedThreadPool(2);
            try {
                Future<NaiveConnectionPool> f1 = pool.submit(NaiveConnectionPool::getInstance);
                Future<NaiveConnectionPool> f2 = pool.submit(NaiveConnectionPool::getInstance);

                NaiveConnectionPool p1 = f1.get(5, TimeUnit.SECONDS);
                NaiveConnectionPool p2 = f2.get(5, TimeUnit.SECONDS);

                // 抓现行验货：两个人抱回来的不是同一个池子，一共造出了 2 个池子、100 条连接，直接突破 50 上限！
                assertNotSame(p1, p2, "两个线程同时穿过 null 检查后各自 new 出实例");
                assertTrue(NaiveConnectionPool.getCreatedInstanceCount() > 1,
                        "实例数应 > 1，实际: " + NaiveConnectionPool.getCreatedInstanceCount());
                assertEquals(2, NaiveConnectionPool.getCreatedInstanceCount());
                assertTrue(NaiveConnectionPool.getTotalConnectionsOpened() > 50,
                        "连接数应 > 50（打挂数据库），实际: " + NaiveConnectionPool.getTotalConnectionsOpened());
                assertEquals(100, NaiveConnectionPool.getTotalConnectionsOpened());
            } finally {
                pool.shutdownNow();
            }
        } finally {
            NaiveConnectionPool.resetForTest();
        }
    }

    // ==================== 第 2 场戏：抓坏代码现行（公共黑板导致 101 的订单算到 202 头上） ====================
    @Test
    void before_statefulSingletonCorruptsUserAcrossThreads() throws Exception {
        // 【辅助代码，先不用细看】这里只是模拟“用户 101 处理到一半，用户 202 插队覆盖公共黑板”的场景，专心看最后串号结果就行
        StatefulOrderService service = StatefulOrderService.INSTANCE;
        CyclicBarrier user1WroteField = new CyclicBarrier(2);
        CountDownLatch user2OverwroteField = new CountDownLatch(1);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<String> user1Future = pool.submit(() -> {
                service.setBeforeProcessHook(() -> {
                    try {
                        user1WroteField.await(5, TimeUnit.SECONDS);
                        user2OverwroteField.await(5, TimeUnit.SECONDS);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
                return service.processOrder(101, "ORD-101");
            });

            user1WroteField.await(5, TimeUnit.SECONDS);
            service.setBeforeProcessHook(null);
            String user2Result = service.processOrder(202, "ORD-202");
            user2OverwroteField.countDown();

            String user1Result = user1Future.get(5, TimeUnit.SECONDS);

            // 抓现行验货：用户 101 的订单 ORD-101 竟然被算到了 202 头上，彻底串号！
            assertEquals("order=ORD-202,processedByUser=202", user2Result);
            assertEquals("order=ORD-101,processedByUser=202", user1Result);
        } finally {
            service.setBeforeProcessHook(null);
            pool.shutdownNow();
        }
    }

    // ==================== 第 3 场戏：好代码大体检（16 个人同时猛冲，三种正确单例稳如泰山） ====================
    @Test
    void after_dclHolderAndEnumPoolsRemainSingleInstanceUnderConcurrency() throws Exception {
        // 【辅助代码，先不用细看】这里只是模拟 16 个人同时来抢，专心看拿到的对象是不是同一个就行
        int threads = 16;
        CountDownLatch startGate = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            Set<DclConnectionPool> dclRefs = Collections.synchronizedSet(new HashSet<>());
            Set<HolderConnectionPool> holderRefs = Collections.synchronizedSet(new HashSet<>());
            Set<EnumConnectionPool> enumRefs = Collections.synchronizedSet(new HashSet<>());

            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    dclRefs.add(DclConnectionPool.getInstance());
                    holderRefs.add(HolderConnectionPool.getInstance());
                    enumRefs.add(EnumConnectionPool.INSTANCE);
                    return null;
                }));
            }
            startGate.countDown();
            for (Future<?> future : futures) {
                future.get(5, TimeUnit.SECONDS);
            }

            // 验货：16 个人拿到的全是同一个对象（去重后只剩 1 个），每种方案都只造了 1 次、只开了 50 条连接！
            // 方案一（双重检查锁）
            assertEquals(1, dclRefs.size());
            assertEquals(1, DclConnectionPool.getCreatedInstanceCount());
            assertEquals(50, DclConnectionPool.getTotalConnectionsOpened());

            // 方案二（静态内部类）
            assertEquals(1, holderRefs.size());
            assertEquals(1, HolderConnectionPool.getCreatedInstanceCount());
            assertEquals(50, HolderConnectionPool.getTotalConnectionsOpened());

            // 方案三（单元素枚举）
            assertEquals(1, enumRefs.size());
            assertEquals(1, EnumConnectionPool.getCreatedInstanceCount());
            assertEquals(50, EnumConnectionPool.getTotalConnectionsOpened());
            assertEquals(50, EnumConnectionPool.INSTANCE.getConnections().size());
        } finally {
            executor.shutdownNow();
        }
    }

    // ==================== 第 4 场戏：模拟黑客走后门（万能钥匙撬门 + 复印机克隆，全被拦死！） ====================
    @Test
    void after_reflectionAndSerializationBackdoorsAreBlocked() throws Exception {
        // 【辅助代码，先不用细看】这里模拟用反射撬门、序列化复印去偷造第二个实例，专心看三种单例是否全挡住了就行
        // 1. 反射攻击测试：三种单例全部报错拦下
        DclConnectionPool dcl = DclConnectionPool.getInstance();
        Constructor<DclConnectionPool> dclCtor = DclConnectionPool.class.getDeclaredConstructor();
        dclCtor.setAccessible(true);
        InvocationTargetException dclEx = assertThrows(InvocationTargetException.class, dclCtor::newInstance);
        assertTrue(dclEx.getCause() instanceof IllegalStateException);

        HolderConnectionPool holder = HolderConnectionPool.getInstance();
        Constructor<HolderConnectionPool> holderCtor = HolderConnectionPool.class.getDeclaredConstructor();
        holderCtor.setAccessible(true);
        InvocationTargetException holderEx = assertThrows(InvocationTargetException.class, holderCtor::newInstance);
        assertTrue(holderEx.getCause() instanceof IllegalStateException);

        Constructor<EnumConnectionPool> enumCtor =
                EnumConnectionPool.class.getDeclaredConstructor(String.class, int.class);
        enumCtor.setAccessible(true);
        assertThrows(IllegalArgumentException.class, () -> enumCtor.newInstance("SECOND", 1));

        // 2. 序列化再反序列化测试：拿回来的依然是同一个原件，没变出第二个实例
        assertSame(dcl, roundTripSerialize(dcl));
        assertSame(holder, roundTripSerialize(holder));
        assertSame(EnumConnectionPool.INSTANCE, roundTripSerialize(EnumConnectionPool.INSTANCE));
    }

    // ==================== 第 5 场戏：好代码大体检（拆掉公共黑板后，绝不再串号） ====================
    @Test
    void after_statelessOrderServicePreservesUserIsolationUnderConcurrency() throws Exception {
        // 【辅助代码，先不用细看】同样模拟“用户 101 处理到一半被用户 202 插队”，专心看最后是否彻底不串号就行
        StatelessOrderService service = StatelessOrderService.INSTANCE;
        CyclicBarrier user1Inside = new CyclicBarrier(2);
        CountDownLatch user2Finished = new CountDownLatch(1);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<String> user1Future = pool.submit(() -> service.processOrder(101, "ORD-101", () -> {
                try {
                    user1Inside.await(5, TimeUnit.SECONDS);
                    user2Finished.await(5, TimeUnit.SECONDS);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));

            user1Inside.await(5, TimeUnit.SECONDS);
            String user2Result = service.processOrder(202, "ORD-202", null);
            user2Finished.countDown();

            String user1Result = user1Future.get(5, TimeUnit.SECONDS);

            // 验货：学号都在各自的局部变量里，101 归 101，202 归 202，彻底告别串号！
            assertEquals("order=ORD-101,processedByUser=101", user1Result);
            assertEquals("order=ORD-202,processedByUser=202", user2Result);
        } finally {
            pool.shutdownNow();
        }
    }

    // 【辅助代码，先不用细看】把对象序列化再反序列化，模拟“复印机克隆”
    @SuppressWarnings("unchecked")
    private static <T> T roundTripSerialize(T obj) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            return (T) ois.readObject();
        }
    }
}
