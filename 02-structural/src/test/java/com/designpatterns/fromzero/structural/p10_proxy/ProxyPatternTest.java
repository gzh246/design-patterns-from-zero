package com.designpatterns.fromzero.structural.p10_proxy;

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
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【故事剧场 · 代理模式】小区大门口有没有保安把关？
 * 下面 3 场戏依次上演：没保安有多危险 -> 静态手写保安怎么拦坏人 -> 动态代理怎么用“一份门卫守则”管住全小区所有大门！
 */
class ProxyPatternTest {

    /**
     * 【第 1 场戏 · 事故现场】小区没门卫、没登记本，路人甲都能直接闯进屋删订单！
     */
    @Test
    void before_unprotectedOrderServiceAllowsUnauthorizedDeleteWithoutAudit() {
        // 摆好道具：屋里存着两张重要订单，可大门口连个保安影子都没有
        var orderService = new com.designpatterns.fromzero.structural.p10_proxy.before.OrderServiceImpl(
                Set.of("ORD-1001", "ORD-1002")
        );

        // 一个连门禁卡都没刷的陌生人直接喊 deleteOrder，老实业主连问都不问就乖乖撕了订单！
        orderService.deleteOrder("ORD-1001");

        // 考官验收惨状：ORD-1001 真的被删光了（containsOrder 返回 false），而且毫无访客监控记录！
        assertFalse(orderService.containsOrder("ORD-1001"));
    }

    /**
     * 【第 2 场戏 · 请来静态保安】给订单大门派一位专职手写保安 OrderServiceProxy！
     */
    @Test
    void after_staticProxyEnforcesAdminAuthAndRecordsAuditLogs() {
        // 摆好门卫亭三件套：刷卡读卡器、访客登记本、屋里真业主 + 门口专职保安
        AuthContext auth = new AuthContext();
        AuditLogger logger = new AuditLogger();
        OrderService real = new OrderServiceImpl(Set.of("ORD-1001"));
        // 注意看变量类型：外面只和保安（proxy）打交道，不直接把真业主暴露在外
        OrderService proxy = new OrderServiceProxy(real, auth, logger);

        // === 考验 1：普通访客 guest_li（admin=false）想删订单 ===
        auth.setCurrentUser(new UserPrincipal("guest_li", false));
        // 保安一眼识破他不是管理员，当场拉警报抛 NoPermissionException 把人赶走！
        assertThrows(NoPermissionException.class, () -> proxy.deleteOrder("ORD-1001"));
        // 考官进屋查看：ORD-1001 完好无损地躺在抽屉里（assertTrue），坏人一根汗毛都没碰到！
        assertTrue(proxy.containsOrder("ORD-1001"));

        // === 考验 2：真管理员 admin_chen（admin=true）刷卡删订单 ===
        auth.setCurrentUser(new UserPrincipal("admin_chen", true));
        // 保安查证无误，爽快放行给屋里业主执行删单
        proxy.deleteOrder("ORD-1001");
        // 考官进屋查看：这回 ORD-1001 已经稳稳删掉了（assertFalse）
        assertFalse(proxy.containsOrder("ORD-1001"));

        // === 翻开访客登记本验收：总共记了 2 笔账，一笔拦人（DENIED），一笔放行（ALLOWED） ===
        assertEquals(2, logger.getLogs().size());
        assertTrue(logger.getLogs().get(0).contains("DENIED"));
        assertTrue(logger.getLogs().get(1).contains("ALLOWED"));
    }

    /**
     * 【第 3 场戏 · 动态代理显神威】只写一份《门卫守则》AuthLogHandler，
     * 让 Java 在运行时自动复制出“订单楼保安”和“用户楼保安”，零重复代码通吃所有业务接口！
     */
    @Test
    void after_jdkDynamicProxyReusesOneHandlerAcrossMultipleServices() {
        // 准备公用读卡器和总访客登记本
        AuthContext auth = new AuthContext();
        AuditLogger logger = new AuditLogger();

        // 变身第 1 个保安：把同一份门卫守则套到“订单楼”大门上
        OrderService orderProxy = AuthLogHandler.createProxy(
                new OrderServiceImpl(Set.of("ORD-2001")),
                OrderService.class,
                auth,
                logger
        );
        // 变身第 2 个保安：继续拿这份守则套到“用户楼”大门上，完全不用手写 UserServiceProxy！
        UserService userProxy = AuthLogHandler.createProxy(
                new UserServiceImpl(),
                UserService.class,
                auth,
                logger
        );

        // 验明正身：确认两个对象确实是运行时自动生成出来的动态代理替身
        assertTrue(Proxy.isProxyClass(orderProxy.getClass()));
        assertTrue(Proxy.isProxyClass(userProxy.getClass()));

        // === 考验 1：普通操作员 operator_wang 去两栋楼同时搞破坏（删订单 + 封用户） ===
        auth.setCurrentUser(new UserPrincipal("operator_wang", false));
        // 两栋楼的机器人保安双双拉响警报拦下！
        assertThrows(NoPermissionException.class, () -> orderProxy.deleteOrder("ORD-2001"));
        assertThrows(NoPermissionException.class, () -> userProxy.lockUser("U-99"));
        // 进屋核实：订单还在、用户也没被封（注意这两句只读查询被保安直接放行了，不会误拦！）
        assertTrue(orderProxy.containsOrder("ORD-2001"));
        assertFalse(userProxy.isLocked("U-99"));

        // === 考验 2：换真管理员 admin_chen 刷卡再办这两件事 ===
        auth.setCurrentUser(new UserPrincipal("admin_chen", true));
        orderProxy.deleteOrder("ORD-2001");
        userProxy.lockUser("U-99");
        // 进屋核实：删单成功、封号成功！
        assertFalse(orderProxy.containsOrder("ORD-2001"));
        assertTrue(userProxy.isLocked("U-99"));

        // === 翻开总登记本验收：4 次敏感操作（2 拦 + 2 放）全记在案，还清清楚楚标出了各自楼名和方法名！ ===
        assertEquals(4, logger.getLogs().size());
        assertTrue(logger.getLogs().get(2).contains("OrderService.deleteOrder"));
        assertTrue(logger.getLogs().get(3).contains("UserService.lockUser"));
    }
}
