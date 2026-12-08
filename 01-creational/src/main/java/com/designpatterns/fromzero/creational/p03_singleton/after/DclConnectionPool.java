package com.designpatterns.fromzero.creational.p03_singleton.after;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【正确示范·方案一 #03上】双重检查锁连接池。
 *
 * 用生活来打比方，这招就像“两道安检 + 贴警示条”来盖全校唯一的总机房：
 * 1. volatile 贴警示条：不准电脑偷偷把造房子的顺序打乱，免得别人拿到还没装修好的“毛坯半成品”；
 * 2. 第一道检查（门外先瞅一眼）：房子早造好时，大家直接领走，不用天天在门外排长队抢锁；
 * 3. 第二道检查（进门上锁后再瞅一眼）：万一刚开业时两个人同时冲到门外，进屋排第二的那个人再看一眼，发现已经造好了就直接收手；
 * 4. 顺带焊死两道后门：防“万能钥匙撬门（反射）”和防“复印机克隆（反序列化）”。
 */
public class DclConnectionPool implements Serializable {

    // 【辅助代码，先不用细看】序列化版本号，专心看下面的 volatile 和 getInstance() 就行
    @Serial
    private static final long serialVersionUID = 1L;

    // 全校公告栏上的固定规矩：连接池永远只开 50 条连接
    public static final int POOL_SIZE = 50;

    // =========================================================================
    // 【第一遍先看这里：基础双重检查锁主干】先盯紧 volatile + 下面 getInstance() 的两道 if
    // =========================================================================

    // 【拆雷关键 1：必须贴上 volatile 警示条！】
    // 电脑执行 new DclConnectionPool() 盖房子时，其实悄悄分了 3 步：
    //   ① 划一块空地（分配内存） -> ② 屋里装好 50 条电话线（初始化） -> ③ 把门牌号挂到 instance 招牌上。
    // 没贴 volatile 时，爱偷懒的电脑可能把顺序打乱成 ① -> ③ -> ②！
    // 如果招牌提前挂出去了，别的线程一看 instance 不空就冲进去拿，拿到的是“电话线还没装好的毛坯半成品”！
    // 贴上 volatile 警示条后，不准电脑打乱顺序，保证必须全部装修完毕再挂牌！
    private static volatile DclConnectionPool instance;
    // 【测试辅助计数器，先不用细看】统计造了几个连接池、开了几条连接
    private static final AtomicInteger CREATED_INSTANCE_COUNT = new AtomicInteger(0);
    private static final AtomicInteger TOTAL_CONNECTIONS_OPENED = new AtomicInteger(0);

    // private final = 建好之后就焊死不能换掉的 50 条连接清单
    private final List<String> connections;

    // 【进阶防线，先不用细看】private 构造器锁死大门，并拦截反射撬门偷造第二个实例
    private DclConnectionPool() {
        synchronized (DclConnectionPool.class) {
            if (instance != null) {
                throw new IllegalStateException("禁止通过反射破坏 DclConnectionPool 单例");
            }
            List<String> list = new ArrayList<>(POOL_SIZE);
            for (int i = 0; i < POOL_SIZE; i++) {
                list.add("dcl-conn-" + TOTAL_CONNECTIONS_OPENED.incrementAndGet());
            }
            this.connections = Collections.unmodifiableList(list);
            CREATED_INSTANCE_COUNT.incrementAndGet();
        }
    }

    // =========================================================================
    // 【第一遍先看这里：基础双重检查锁主干】核心三步走
    // =========================================================================
    // static 公共取号口：直接用类名就能拿到全校唯一的连接池
    public static DclConnectionPool getInstance() {
        // 【拆雷关键 2（第一道 if：门外先瞅一眼）】
        // 99.99% 的时候连接池早就建好了，直接跳过排队上锁、立刻领走，又快又省事！
        if (instance == null) {
            // 只有在“好像还没建好”的极少数瞬间，才给门加把锁（synchronized），让大家排队逐个进屋
            synchronized (DclConnectionPool.class) {
                // 【拆雷关键 3（第二道 if：进屋后再瞅一眼）】
                // 假设刚才小红和小明一起通过了第一道 if，小明抢先上锁进屋造好了池子；
                // 等轮到小红进屋时，再看一眼发现 instance 已经不空了，就不会傻傻再 new 第二个！
                if (instance == null) {
                    instance = new DclConnectionPool();
                }
            }
        }
        // 把唯一且装修完好的连接池交出去
        return instance;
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

    // 【进阶防线，先不用细看】防反序列化复印出第二个实例，直接交回唯一正主
    @Serial
    private Object readResolve() {
        return getInstance();
    }
}
