package com.designpatterns.fromzero.structural.p10_proxy.after;

import java.util.Objects;

/**
 * 【角色自我介绍 · 静态代理保安】嗨，我是专门守在“订单业主家门口”的专职手写保安！
 * 我和真业主签同一份 OrderService 合同，删单前先查管理员通行证、再记访客本，合格了才放行。
 * 缺点是只认这一扇门：小区每多一栋楼就得再抄一个保安类，想一份守则管全小区请看 AuthLogHandler。
 */
public class OrderServiceProxy implements OrderService {
    private final OrderService real;
    private final AuthContext authContext;
    private final AuditLogger auditLogger;

    public OrderServiceProxy(OrderService real, AuthContext authContext, AuditLogger auditLogger) {
        this.real = Objects.requireNonNull(real, "real must not be null");
        this.authContext = Objects.requireNonNull(authContext, "authContext must not be null");
        this.auditLogger = Objects.requireNonNull(auditLogger, "auditLogger must not be null");
    }

    @Override
    public void deleteOrder(String orderId) {
        // === 第 1 步（保安站岗把关）：先看通行证！没刷卡（null）或者不是管理员（!admin），一律挡在门外！ ===
        UserPrincipal user = authContext.getCurrentUser();
        if (user == null || !user.admin()) {
            // 没刷卡的陌生人统一记成 "ANONYMOUS"（匿名访客），刷过卡的记下真实名字
            String actor = user == null ? "ANONYMOUS" : user.username();
            // 把这次“越权闯门被拦”记在访客本上留作证据
            auditLogger.record(actor, "OrderService.deleteOrder", "DENIED orderId=" + orderId);
            // 当场拉响无权限警报赶人，下面那行 real.deleteOrder 绝对不会被执行到！
            throw new NoPermissionException("只有管理员能删除订单: actor=" + actor);
        }
        // 核实是管理员本人：先在访客本上记一笔“已放行”
        auditLogger.record(user.username(), "OrderService.deleteOrder", "ALLOWED orderId=" + orderId);

        // === 第 2 步（放行进门）：安检全过了，这才请屋里真业主出来把订单删掉 ===
        real.deleteOrder(orderId);
    }

    @Override
    public boolean containsOrder(String orderId) {
        // 静态代理最烦人的地方就在这：问句“订单在不在”本来不需要保安操心，可还是得手写一句传话代码
        return real.containsOrder(orderId);
    }
}
