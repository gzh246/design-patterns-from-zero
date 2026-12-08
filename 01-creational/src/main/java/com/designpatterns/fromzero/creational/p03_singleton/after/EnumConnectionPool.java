package com.designpatterns.fromzero.creational.p03_singleton.after;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【正确示范·方案三 #03下】单元素枚举（Enum）连接池——最省心、最结实的“铁桶保险箱”！
 *
 * 用生活来打比方：
 * 枚举（enum）就像国家造币厂盖了钢印的“唯一限量纪念币”，只写了 INSTANCE 这 1 个名字。
 * 只要你不强求“拖到第一次使用时再现造”，直接用单元素枚举就是最省心的做法，Java 底层自动帮你焊死 3 道后门：
 * 1. 天生防并发撞车：加载这个枚举时，Java 自动上锁且只造这一枚；
 * 2. 天生防撬门（反射）：Java 底层直接禁止反射强行造新的枚举实例；
 * 3. 天生防复印（反序列化）：拆包时按名字直接把原件递回来，绝不造第二枚！
 */
public enum EnumConnectionPool {

    // 全班唯一的连接池正主！外面直接喊 EnumConnectionPool.INSTANCE 就能拿到，不用写 getInstance()
    INSTANCE;

    // 贴在墙上的固定规矩：固定开 50 条连接
    public static final int POOL_SIZE = 50;

    // 【测试辅助计数器，先不用细看】统计造了几个连接池、开了几条连接
    private static final class Counters {
        private static final AtomicInteger CREATED_INSTANCE_COUNT = new AtomicInteger(0);
        private static final AtomicInteger TOTAL_CONNECTIONS_OPENED = new AtomicInteger(0);
    }

    // private final = 建好就锁死不能换掉的 50 条连接清单
    private final List<String> connections;

    // 枚举的构造方法天生默认是 private（大门自己就是锁死的），外界绝对无法 new
    EnumConnectionPool() {
        // 第 1 步：准备装 50 条连接的小本子
        List<String> list = new ArrayList<>(POOL_SIZE);
        // 第 2 步：循环 50 次，逐条登记编号并让总连接数加 1
        for (int i = 0; i < POOL_SIZE; i++) {
            list.add("enum-conn-" + Counters.TOTAL_CONNECTIONS_OPENED.incrementAndGet());
        }
        // 第 3 步：给本子套上只读保护膜，外面只许看不许改
        this.connections = Collections.unmodifiableList(list);
        // 第 4 步：记账“实例数 +1”
        Counters.CREATED_INSTANCE_COUNT.incrementAndGet();
    }

    public List<String> getConnections() {
        return connections;
    }

    // 按序号轮流借用一条连接：用取模像转盘一样循环取号，不会越界
    public String acquireConnection(int index) {
        return connections.get(Math.floorMod(index, connections.size()));
    }

    public static int getCreatedInstanceCount() {
        return Counters.CREATED_INSTANCE_COUNT.get();
    }

    public static int getTotalConnectionsOpened() {
        return Counters.TOTAL_CONNECTIONS_OPENED.get();
    }
}
