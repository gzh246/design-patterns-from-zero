package com.designpatterns.fromzero.katas.kata05_order_state;

import com.designpatterns.fromzero.katas.kata05_order_state.starter.OrderContext;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 【第 5 关 · 你的通关考卷（验收 starter/，运行 mvn test -Pverify-starter 批改）】
 * 用三场网购全流程大考来验收你的状态模式：1）走通标准主链路并记好流水账；
 * 2）测取消分支与死单封口；3）在 5 个阶段挨个乱点非法按钮，确认每次都报异常且绝不弄脏当前状态！
 * 小提示：order::ship 是 Java 的方法引用写法，意思是“准备去执行 order.ship() 看看它会不会抛异常”！
 */
class Kata05StarterAcceptanceTest {

    @Test
    void happyPathTransitionsFromUnpaidToCompleted() {
        // 考题 1（标准网购主线）：刚下单 UNPAID -> 付款 PAID -> 发货 SHIPPED -> 签收 COMPLETED。
        // 如果这里报红：检查状态切换顺序和写进 transitionLog 的文字格式是否完全一致！
        OrderContext order = new OrderContext("ORD-501");
        // 新订单刚诞生时，必须稳稳处于 UNPAID（待支付）
        assertEquals("UNPAID", order.getStatus());

        // 第 1 步：顾客付钱 -> 变 PAID
        order.pay();
        assertEquals("PAID", order.getStatus());

        // 第 2 步：仓库发货 -> 变 SHIPPED
        order.ship();
        assertEquals("SHIPPED", order.getStatus());

        // 第 3 步：顾客拆箱确认收货 -> 变 COMPLETED
        order.confirmDelivery();
        assertEquals("COMPLETED", order.getStatus());

        // 核对流水账本：三次合法切换必须按顺序整整齐齐记在账本里
        assertEquals(
                List.of("PAY -> PAID", "SHIP -> SHIPPED", "CONFIRM -> COMPLETED"),
                order.getTransitionLog()
        );
    }

    @Test
    void allowsCancellingUnpaidAndPaidOrdersAndBlocksTerminalTransitions() {
        // 考题 2（后悔药与终态封条）：没发货前的待支付、已支付订单都允许取消；
        // 但一旦贴上 CANCELLED 终态封条，4 个按钮全按一遍都必须报错，绝不许死灰复燃！
        // 如果这里报红：检查 CancelledState 里是不是 4 个动作全都抛了 IllegalStateException。
        OrderContext unpaidOrder = new OrderContext("ORD-502");
        unpaidOrder.cancel();
        assertEquals("CANCELLED", unpaidOrder.getStatus());
        // 贴上取消封条后，疯狂测试 pay/ship/confirmDelivery/cancel，统统拒之门外！
        assertThrows(IllegalStateException.class, unpaidOrder::pay);
        assertThrows(IllegalStateException.class, unpaidOrder::ship);
        assertThrows(IllegalStateException.class, unpaidOrder::confirmDelivery);
        assertThrows(IllegalStateException.class, unpaidOrder::cancel);
        // 确认一通乱点后，订单状态绝没被偷偷改掉
        assertEquals("CANCELLED", unpaidOrder.getStatus());

        // 另一张单：付完钱但仓库还没发货，顾客反悔取消 -> 也应该顺利变成 CANCELLED
        OrderContext paidOrder = new OrderContext("ORD-503");
        paidOrder.pay();
        paidOrder.cancel();
        assertEquals("CANCELLED", paidOrder.getStatus());
    }

    @Test
    void rejectsIllegalTransitionsAndPreservesCurrentState() {
        // 考题 3（全阶段乱点按钮压力测试）：像调皮小孩一样在每个阶段狂点所有不合法的按钮！
        // 如果这里报红：看看是在哪个阶段漏拦了非法操作，或者报错后状态/日志不小心被弄脏了。
        OrderContext order = new OrderContext("ORD-504");
        // 阶段 1（UNPAID 待支付）：想白嫖发货、想直接确认收货 -> 统统报错，状态仍是 UNPAID 且日志为 0 条！
        assertThrows(IllegalStateException.class, order::ship);
        assertThrows(IllegalStateException.class, order::confirmDelivery);
        // 重点核对：非法动作被拦住时，状态和流水账本都不能被弄脏
        assertEquals("UNPAID", order.getStatus());
        assertEquals(0, order.getTransitionLog().size());

        // 阶段 2（PAID 已支付）：禁止重复扣钱、禁止货还没发就确认收货，状态稳稳留在 PAID
        order.pay();
        assertThrows(IllegalStateException.class, order::pay);
        assertThrows(IllegalStateException.class, order::confirmDelivery);
        assertEquals("PAID", order.getStatus());

        // 阶段 3（SHIPPED 已发货）：禁止再付钱、再发一次货、以及快递在路上强行取消！
        order.ship();
        assertThrows(IllegalStateException.class, order::pay);
        assertThrows(IllegalStateException.class, order::ship);
        assertThrows(IllegalStateException.class, order::cancel);
        assertEquals("SHIPPED", order.getStatus());

        // 阶段 4（COMPLETED 已完成终态）：4 个按钮全部封死，订单永久保持 COMPLETED！
        order.confirmDelivery();
        assertThrows(IllegalStateException.class, order::pay);
        assertThrows(IllegalStateException.class, order::ship);
        assertThrows(IllegalStateException.class, order::confirmDelivery);
        assertThrows(IllegalStateException.class, order::cancel);
        // 最终确认：完结的订单一辈子都稳稳停在 COMPLETED
        assertEquals("COMPLETED", order.getStatus());
    }
}
