package com.designpatterns.fromzero.behavioral.p20_state;

import com.designpatterns.fromzero.behavioral.p20_state.after.OrderContext;
import com.designpatterns.fromzero.behavioral.p20_state.after.PaidState;
import com.designpatterns.fromzero.behavioral.p20_state.after.ShippedState;
import com.designpatterns.fromzero.behavioral.p20_state.after.UnpaidState;
import com.designpatterns.fromzero.behavioral.p20_state.before.StringStatusOrder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【小实验场】用两场对比实验，亲眼看看“状态模式（闯关状态卡 / 红绿灯）”怎么管住糊涂订单！
 *
 * 实验 1：改造前用文字标签记状态，连出两场大事故——没付钱直接发了货，还手抖把 "已支付" 打成 "己支付"；
 * 实验 2：改造后换成一张张有规矩的状态卡，未支付卡直接挡住发货，每一步流转都清清楚楚、绝不乱套！
 */
class OrderStateTest {

    /** 实验 1：重现改造前用普通文字记状态的两个经典翻车现场。 */
    @Test
    void before_stringStatusAllowsUnpaidShipmentAndSilentTypo() {
        // 第 1 步（复现事故 1）：造一笔贴着 "待支付" 文字标签的旧订单
        StringStatusOrder unpaidOrder = new StringStatusOrder();
        assertEquals("待支付", unpaidOrder.getState());

        // 惨案！一分钱都没付直接点发货，结果因为 ship() 里分支漏挡，居然直接变成了 "已发货"！
        unpaidOrder.ship();
        assertEquals("已发货", unpaidOrder.getState());

        // 第 2 步（复现事故 2）：再造一笔旧订单，老老实实调用付款
        StringStatusOrder paidTypoOrder = new StringStatusOrder();

        // 惨案！pay() 里手抖写成了 "己支付"，电脑不报错，但后面拿正规 "已支付" 一比对竟然不认识！
        paidTypoOrder.pay();
        assertEquals("己支付", paidTypoOrder.getState());
        // isStandardPaid() 拿正规的 "已支付" 去比对，结果返回 false，悄悄出大问题！
        assertFalse(paidTypoOrder.isStandardPaid());
    }

    /** 实验 2：验证改造后的“闯关状态卡”完整生命周期与非法操作拦截！ */
    @Test
    void after_orderStateRejectsUnpaidShipAndEnforcesLifecycle() {
        // 第 1 步：造一笔拿闯关状态卡的新订单——一出生手里就稳稳握着“未支付卡（UnpaidState）”
        OrderContext order = new OrderContext();
        // assertInstanceOf 检查手里拿的确实是正规的 UnpaidState 卡片对象，绝不是容易拼错的文字
        assertInstanceOf(UnpaidState.class, order.getState());
        assertEquals("UNPAID", order.getStateName());

        // 第 2 步（守住红灯关）：还没付钱就想发货？未支付卡当场喊“门都没有！”抛异常拦停！
        IllegalStateException shipBeforePay = assertThrows(IllegalStateException.class, order::ship);
        assertTrue(shipBeforePay.getMessage().contains("未支付"));
        // 拦停之后再看一眼：状态稳稳停在 UNPAID，绝没有偷偷变成已发货
        assertEquals("UNPAID", order.getStateName());

        // 第 3 步（过关换卡：未支付卡 → 已支付卡）：付钱后立刻换成正规的 PaidState 卡片
        order.pay();
        assertInstanceOf(PaidState.class, order.getState());
        assertEquals("PAID", order.getStateName());
        // 已经拿着已支付卡了，再想付一次钱？立刻抛异常拦住，绝不重复扣款！
        assertThrows(IllegalStateException.class, order::pay);

        // 第 4 步（过关换卡：已支付卡 → 已发货卡）：绿灯发货换成 ShippedState 卡片
        order.ship();
        assertInstanceOf(ShippedState.class, order.getState());
        assertEquals("SHIPPED", order.getStateName());
        // 包裹已经上了快递车：既不准直接取消，也不准重复发第二次货！
        assertThrows(IllegalStateException.class, order::cancel);
        assertThrows(IllegalStateException.class, order::ship);

        // 第 5 步（测试取消路线：未支付卡 → 已取消终局卡）：新开一笔未支付订单直接点取消
        OrderContext toCancel = new OrderContext();
        toCancel.cancel();
        // 换上了 CANCELLED 终局卡，游戏结束——再想补付钱？门都没有，直接抛异常！
        assertEquals("CANCELLED", toCancel.getStateName());
        assertThrows(IllegalStateException.class, toCancel::pay);
    }
}
