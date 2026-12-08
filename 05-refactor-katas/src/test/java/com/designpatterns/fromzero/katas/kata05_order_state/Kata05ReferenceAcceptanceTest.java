package com.designpatterns.fromzero.katas.kata05_order_state;

import com.designpatterns.fromzero.katas.kata05_order_state.reference.OrderContext;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 【第 5 关 · 参考答案体检单（验收 reference/）】
 * 检验参考答案的 5 张状态卡片能否丝滑走完主线、优雅处理取消，并像铁桶一样挡住所有越级乱点！
 * 小贴士：下面写到的 order::pay 是 Java 的“方法引用”简写，意思和 () -> order.pay() 完全一样哦！
 */
class Kata05ReferenceAcceptanceTest {

    @Test
    void happyPathTransitionsFromUnpaidToCompleted() {
        // 故事 1（标准网购主线）：新单 UNPAID -> 付款 PAID -> 发货 SHIPPED -> 签收 COMPLETED
        OrderContext order = new OrderContext("ORD-501");
        // 刚下完单，手里默认握着“待支付卡”
        assertEquals("UNPAID", order.getStatus());

        // 第 1 次换卡：UnpaidState 帮大管家换成 PaidState
        order.pay();
        assertEquals("PAID", order.getStatus());

        // 第 2 次换卡：PaidState 帮大管家换成 ShippedState
        order.ship();
        assertEquals("SHIPPED", order.getStatus());

        // 第 3 次换卡：ShippedState 帮大管家换成 CompletedState
        order.confirmDelivery();
        assertEquals("COMPLETED", order.getStatus());

        // 核对流水账本：3 次合法换卡的记录一字不差
        assertEquals(
                List.of("PAY -> PAID", "SHIP -> SHIPPED", "CONFIRM -> COMPLETED"),
                order.getTransitionLog()
        );
    }

    @Test
    void allowsCancellingUnpaidAndPaidOrdersAndBlocksTerminalTransitions() {
        // 故事 2（取消分支与终态封印）：未支付/已支付都能取消；进了 CANCELLED 终态后 4 个按钮全部封死！
        OrderContext unpaidOrder = new OrderContext("ORD-502");
        unpaidOrder.cancel();
        assertEquals("CANCELLED", unpaidOrder.getStatus());
        // 逐个狂点 4 个按钮：CancelledState 拒绝支付、发货、签收、重复取消，杜绝“死单复活”
        assertThrows(IllegalStateException.class, unpaidOrder::pay);
        assertThrows(IllegalStateException.class, unpaidOrder::ship);
        assertThrows(IllegalStateException.class, unpaidOrder::confirmDelivery);
        assertThrows(IllegalStateException.class, unpaidOrder::cancel);
        // 确认经过一顿乱点后，状态依然稳稳保持 CANCELLED
        assertEquals("CANCELLED", unpaidOrder.getStatus());

        // 另一张单：已支付但还没发货前取消 -> PaidState 也允许切到 CANCELLED
        OrderContext paidOrder = new OrderContext("ORD-503");
        // 先付款变成 PAID，再趁还没发货赶紧点取消 -> 顺利变成 CANCELLED
        paidOrder.pay();
        paidOrder.cancel();
        assertEquals("CANCELLED", paidOrder.getStatus());
    }

    @Test
    void rejectsIllegalTransitionsAndPreservesCurrentState() {
        // 故事 3（全矩阵防乱点体检）：在每个阶段尝试所有禁止动作，验证抛异常且绝不破坏原状态和日志！
        OrderContext order = new OrderContext("ORD-504");
        // 阶段 1（UNPAID 待支付）：挡住“没付钱就白嫖发货”和“没发货就签收”，且账本保持 0 条不脏！
        assertThrows(IllegalStateException.class, order::ship);
        assertThrows(IllegalStateException.class, order::confirmDelivery);
        // 双重确认：被拦截后状态和日志纹丝不动，没留下任何脏数据
        assertEquals("UNPAID", order.getStatus());
        assertEquals(0, order.getTransitionLog().size());

        // 阶段 2（PAID 已支付）：先合法付款进入 PAID，再测试挡住“重复扣钱”和“未发货就提前签收”
        order.pay();
        assertThrows(IllegalStateException.class, order::pay);
        assertThrows(IllegalStateException.class, order::confirmDelivery);
        // 被拦截后稳稳留在 PAID
        assertEquals("PAID", order.getStatus());

        // 阶段 3（SHIPPED 已发货）：先合法发货进入 SHIPPED，再挡住再付钱、重复发货和快递在路上直接取消
        order.ship();
        assertThrows(IllegalStateException.class, order::pay);
        assertThrows(IllegalStateException.class, order::ship);
        assertThrows(IllegalStateException.class, order::cancel);
        // 被拦截后稳稳留在 SHIPPED
        assertEquals("SHIPPED", order.getStatus());

        // 阶段 4（COMPLETED 终态）：合法签收后进入终点站，4 个按钮全部封死，订单永久锁死在 COMPLETED！
        order.confirmDelivery();
        assertThrows(IllegalStateException.class, order::pay);
        assertThrows(IllegalStateException.class, order::ship);
        assertThrows(IllegalStateException.class, order::confirmDelivery);
        assertThrows(IllegalStateException.class, order::cancel);
        // 确认终态不可逆转
        assertEquals("COMPLETED", order.getStatus());
    }
}
