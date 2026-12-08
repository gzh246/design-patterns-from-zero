package com.designpatterns.fromzero.behavioral.p17_observer;

import com.designpatterns.fromzero.behavioral.p17_observer.after.InventoryObserver;
import com.designpatterns.fromzero.behavioral.p17_observer.after.LogObserver;
import com.designpatterns.fromzero.behavioral.p17_observer.after.NotifyObserver;
import com.designpatterns.fromzero.behavioral.p17_observer.after.Order;
import com.designpatterns.fromzero.behavioral.p17_observer.after.OrderEventBus;
import com.designpatterns.fromzero.behavioral.p17_observer.after.OrderObserver;
import com.designpatterns.fromzero.behavioral.p17_observer.after.PointsObserver;
import com.designpatterns.fromzero.behavioral.p17_observer.before.MonolithicOrder;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【小实验场】用两场对比实验，亲眼看看“观察者模式（校园大喇叭广播）”怎么让订单松绑！
 *
 * 实验 1：改造前订单自己跑断腿挨个敲门，想临时加个“返佣”新听众根本办不到；
 * 实验 2：改造后用上校园大喇叭，想加新听众随时登记、活动结束随时退订，订单代码一字不用改！
 */
class ObserverOrderTest {

    /** 实验 1：验证改造前的旧订单把下游写死了，无法动态挂载新听众。 */
    @Test
    void before_monolithicOrderCannotAttachDynamicObservers() {
        // 第 1 步：请出改造前“大包大揽、自己跑断腿”的旧订单
        MonolithicOrder order = new MonolithicOrder("ORD-301");

        // 第 2 步：不加新动作（传 null）时，写死在里面的 4 件老活儿确实能按部就班跑完
        order.paySuccess(null);
        assertEquals(4, order.getExecutedActions().size());

        // 第 3 步：一旦想临时加个“返佣（COMMISSION）”动作，不改老代码立刻抛异常拒绝！
        assertThrows(UnsupportedOperationException.class, () -> order.paySuccess("COMMISSION"));
    }

    /** 实验 2：验证改造后的校园大喇叭——支持随时报名听广播，也支持活动结束随时退订！ */
    @Test
    void after_eventBusSupportsDynamicSubscriptionAndRemoval() {
        // 第 1 步：搬出“校园大喇叭”和一本大家共用的活动记录本（trace）
        List<String> trace = new ArrayList<>();
        OrderEventBus eventBus = new OrderEventBus();

        // 叫来 4 位常驻听众（仓库、短信、积分、日志）
        OrderObserver inventory = new InventoryObserver(trace);
        OrderObserver notify = new NotifyObserver(trace);
        OrderObserver points = new PointsObserver(trace);
        OrderObserver log = new LogObserver(trace);
        // 顺手现写第 5 位临时听众“返佣小助手”：不用新建类文件，也能直接上操场听广播！
        OrderObserver commission = event -> trace.add("COMMISSION_PAID:" + event.orderId());

        // 5 位听众依次到大喇叭广播站报名登记（订阅）
        eventBus.subscribe(inventory);
        eventBus.subscribe(notify);
        eventBus.subscribe(points);
        eventBus.subscribe(log);
        eventBus.subscribe(commission);

        // 第 2 步：第一笔订单（顾客 U-01 花了 199.5 元）付款成功，只管对着大喇叭喊一声！
        Order order1 = new Order("ORD-401", "U-01", 199.5, eventBus);
        order1.paySuccess();

        // 第 3 步：核对结果——订单已标记支付，且 5 位听众全都听见广播、各自完成了本职工作！
        assertTrue(order1.isPaid());
        assertEquals(List.of(
                "INVENTORY_DEDUCTED:ORD-401",     // 仓库员扣了库存
                "NOTIFICATION_SENT:ORD-401->U-01",// 短信员给 U-01 发了通知
                "POINTS_ADDED:U-01:199",          // 积分员按 199.5 向下取整发了 199 积分
                "LOG_RECORDED:ORD-401",           // 记录员记了日志
                "COMMISSION_PAID:ORD-401"         // 临时来的返佣听众也成功干了活！
        ), trace);

        // 第 4 步：模拟促销活动结束！先清空记录本，把“返佣”和“日志”两位听众从名单里退订
        // 注意看：Order 订单类一行代码都没改！
        trace.clear();
        assertTrue(eventBus.unsubscribe(commission));
        assertTrue(eventBus.unsubscribe(log));
        // 数一数操场上现在还剩几位听众：5 - 2 = 3 位（库存、短信、积分）
        assertEquals(3, eventBus.subscriberCount());

        // 第 5 步：第二笔订单（顾客 U-02 花了 50 元）付款成功，再拉响一次校园大喇叭
        Order order2 = new Order("ORD-402", "U-02", 50.0, eventBus);
        order2.paySuccess();

        // 第 6 步：验收退订效果——记录本里正好只有留下的 3 位听众的动作
        assertEquals(3, trace.size());
        // 确认退订的“返佣”和“日志”安安静静，没有再收到这次广播！
        assertFalse(trace.stream().anyMatch(s -> s.startsWith("COMMISSION_PAID")));
        assertFalse(trace.stream().anyMatch(s -> s.startsWith("LOG_RECORDED")));
    }
}
