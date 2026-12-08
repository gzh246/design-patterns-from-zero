package com.designpatterns.fromzero.katas.kata05_order_state;

import com.designpatterns.fromzero.katas.kata05_order_state.starter.OrderContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 【第 5 关 · 案发现场取证本（坏味道复现测试）】
 * 默认 mvn test 会通过本测试——它专门留存老代码“字符串状态机”连环闯祸的铁证：
 * 没给钱就白嫖发货 -> 快递在路上还能直接取消 -> 已取消的死单居然还能重新复活付钱！
 */
class Kata05StarterSmellTest {

    @Test
    void baselineHappyPathWorksInStarter() {
        // 故事 1（老实顾客按步走）：付钱 -> 发货 -> 确认收货，老实走正路时老代码看起来一切正常
        OrderContext order = new OrderContext("ORD-001");
        order.pay();
        order.ship();
        order.confirmDelivery();
        // 验证正常路径最终确实到了 COMPLETED
        assertEquals("COMPLETED", order.getStatus());
    }

    @Test
    void reproducesUnpaidShippingAndIllegalStateTransitionBugs() {
        // 故事 2（三连离谱越级事故）：新建一笔还没付钱（UNPAID）的订单 "ORD-BAD-1"
        OrderContext unpaidOrder = new OrderContext("ORD-BAD-1");

        // 罪证 1（白嫖发货）：一分钱都没付直接点 ship()，老代码漏了检查，竟然直接变成 SHIPPED！
        unpaidOrder.ship();
        assertEquals("SHIPPED", unpaidOrder.getStatus());

        // 罪证 2（半路强行取消）：货都已经在快递车上了，点 cancel() 竟然也能直接改成 CANCELLED！
        unpaidOrder.cancel();
        assertEquals("CANCELLED", unpaidOrder.getStatus());

        // 罪证 3（僵尸单复活）：已经作废取消的订单，点 pay() 竟然又起死回生变成了 PAID！
        unpaidOrder.pay();
        assertEquals("PAID", unpaidOrder.getStatus());
    }
}
