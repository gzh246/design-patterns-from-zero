package com.designpatterns.fromzero.creational.p03_singleton.before;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【反面教材 #03上】没加锁的“懒汉式”连接池（NaiveConnectionPool）。
 *
 * 用生活来打比方：
 * “数据库连接池”就像学校里专门打电话订餐的“总机房”，全校只允许建 1 个总机房，里面最多拉 50 条电话线（连接）；
 * “懒汉式”的意思是：平时不提前建机房，等第 1 个同学来借电话线时再现建。
 *
 * 这段代码为什么会闯大祸？
 * 平时只有 1 个人慢慢用的时候一切正常；可一旦下课铃一响，2 个同学（线程）在同一毫秒同时冲到门口，
 * 两个人一起往屋里探头一看：“咦，还没建机房呢！”于是各自造了一个总机房，
 * 瞬间拉出 100 条电话线（超过了 50 条上限），把对面数据库直接打崩溃！
 */
public class NaiveConnectionPool {

    // public static final = 贴在全校公告栏上的死规矩，谁都能看、谁也改不了：一个池子固定开 50 条连接
    public static final int POOL_SIZE = 50;

    // private static = 全班共用的一张“唯一总机房”登记牌；只有本类自己能改，刚启动时还没建所以是 null
    private static NaiveConnectionPool instance;
    // 【测试辅助字段，先不用细看】统计造了几个连接池、开了几条连接，以及在测试里稳定制造并发撞车
    private static final AtomicInteger CREATED_INSTANCE_COUNT = new AtomicInteger(0);
    private static final AtomicInteger TOTAL_CONNECTIONS_OPENED = new AtomicInteger(0);
    private static volatile Runnable beforeCreateHook;

    // private final = 这个总机房专属的 50 条电话线清单，建好之后就不能换成别的清单
    private final List<String> connections;

    // private 构造方法 = 把大门锁上，不准外面随便用 new 造出第二个自己
    private NaiveConnectionPool() {
        // 第 1 步：准备一个能装 50 条连接的小本子（ArrayList）
        List<String> list = new ArrayList<>(POOL_SIZE);
        // 第 2 步：循环 50 次，一条一条把电话线编号记进本子里
        for (int i = 0; i < POOL_SIZE; i++) {
            // 每开一条新连接，总计数器安全地加 1 并拿到新编号
            int connId = TOTAL_CONNECTIONS_OPENED.incrementAndGet();
            list.add("naive-conn-" + connId);
        }
        // 第 3 步：给本子套一层“透明防篡改保护膜”（unmodifiableList），外面只能看、不准乱增删
        this.connections = Collections.unmodifiableList(list);
        // 第 4 步：实例计数器加 1，记账“又多造出来一个连接池”
        CREATED_INSTANCE_COUNT.incrementAndGet();
    }

    // static 方法 = 全班共用的公共窗口，不用先买个人版本，直接喊类名 NaiveConnectionPool.getInstance() 就能领
    public static NaiveConnectionPool getInstance() {
        // 【事故爆雷口】检查“是不是还没造”和“动手造”之间没有上锁！
        // 第 1 步：小明（线程 A）看一眼 instance 是空的，刚想动手造；同一瞬间小红（线程 B）也看了一眼，发现还是空的！
        if (instance == null) {
            Runnable hook = beforeCreateHook;
            if (hook != null) {
                // 第 2 步（演习停顿点）：测试时故意让先来的小明在这里等半步，确保小红也挤进上面的 if 门缝
                hook.run();
            }
            // 第 3 步（灾难发生）：小明和小红各自执行一次 new，平白造出 2 个连接池、100 条连接，直接把数据库打爆！
            NaiveConnectionPool created = new NaiveConnectionPool();
            instance = created;
            return created;
        }
        // 第 4 步：之后再来的同学，直接领走登记牌上指着的那个连接池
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

    // 【测试辅助代码，先不用细看】装卸演习停顿点和重置测试状态
    public static void setBeforeCreateHook(Runnable hook) {
        beforeCreateHook = hook;
    }

    public static void resetForTest() {
        instance = null;
        beforeCreateHook = null;
        CREATED_INSTANCE_COUNT.set(0);
        TOTAL_CONNECTIONS_OPENED.set(0);
    }
}
