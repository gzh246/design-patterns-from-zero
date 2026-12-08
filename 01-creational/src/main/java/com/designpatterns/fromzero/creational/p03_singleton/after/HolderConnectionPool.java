package com.designpatterns.fromzero.creational.p03_singleton.after;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【正确示范·方案二 #03上】静态内部类（Holder）连接池——手写“按需再造”单例的首选！
 *
 * 用生活来打比方：
 * 自己写两道 if、上锁、贴 volatile 很容易手抖写错，那能不能交给 Java 底层来兜底？
 * 可以！我们把唯一连接池藏进一个叫 Holder 的“小抽屉”里：
 * 1. 没人要连接池时，Java 根本不会去拉这个小抽屉（不白占内存，这就是“懒加载”）；
 * 2. 第一次有人调用 getInstance() 去摸抽屉时，Java 自动上锁且保证只造一次；
 * 3. 以后大家再来拿，直接伸手取，连锁都不用碰，又快又安全！
 * 4. 顺带加上防反射和防反序列化的保安。
 */
public class HolderConnectionPool implements Serializable {

    // 【辅助代码，先不用细看】序列化版本号、防反射开关与测试计数器
    @Serial
    private static final long serialVersionUID = 1L;

    public static final int POOL_SIZE = 50;

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final AtomicInteger CREATED_INSTANCE_COUNT = new AtomicInteger(0);
    private static final AtomicInteger TOTAL_CONNECTIONS_OPENED = new AtomicInteger(0);

    // private final = 建好就不能换掉的 50 条连接清单
    private final List<String> connections;

    // 【进阶防线，先不用细看】锁死构造方法并拦住反射偷造第二个实例
    private HolderConnectionPool() {
        if (!INITIALIZED.compareAndSet(false, true)) {
            throw new IllegalStateException("禁止通过反射破坏 HolderConnectionPool 单例");
        }
        List<String> list = new ArrayList<>(POOL_SIZE);
        for (int i = 0; i < POOL_SIZE; i++) {
            list.add("holder-conn-" + TOTAL_CONNECTIONS_OPENED.incrementAndGet());
        }
        this.connections = Collections.unmodifiableList(list);
        CREATED_INSTANCE_COUNT.incrementAndGet();
    }

    // 【核心妙招：藏在屋里的“静态小抽屉 Holder” = 按需才造 + 天生不撞车！】
    // 1. 按需才造（懒加载）：只要没人喊 getInstance()，Java 管家连这个小抽屉看都不看一眼，零浪费；
    // 2. 天生安全（零手写锁）：第一次有人打开抽屉拿 INSTANCE 时，Java 管家自己会上锁且只初始化这一次，
    //    我们一行 synchronized、一行 volatile 都不用写，绝不会写漏踩坑！
    private static final class Holder {
        // 全班共用的唯一正主，藏在小抽屉里等第一次被叫到名字才出生
        private static final HolderConnectionPool INSTANCE = new HolderConnectionPool();
    }

    // static 公共取号口：直接用类名就能拿到小抽屉里那唯一一份连接池
    public static HolderConnectionPool getInstance() {
        return Holder.INSTANCE;
    }

    public List<String> getConnections() {
        return connections;
    }

    public static int getCreatedInstanceCount() {
        return CREATED_INSTANCE_COUNT.get();
    }

    public static int getTotalConnectionsOpened() {
        return TOTAL_CONNECTIONS_OPENED.get();
    }

    // 【进阶防线，先不用细看】防反序列化复印出第二个实例，直接返回唯一正主
    @Serial
    private Object readResolve() {
        return Holder.INSTANCE;
    }
}
