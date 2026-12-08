package com.designpatterns.fromzero.behavioral.p23_mediator;

import com.designpatterns.fromzero.behavioral.p23_mediator.after.AddressComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.CouponComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.OrderPageMediator;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.PointsComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.PriceComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.ShippingComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.SubmitButtonComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.before.TangledCheckoutPage.CouponWidget;
import com.designpatterns.fromzero.behavioral.p23_mediator.before.TangledCheckoutPage.PointsWidget;
import com.designpatterns.fromzero.behavioral.p23_mediator.before.TangledCheckoutPage.PriceWidget;
import com.designpatterns.fromzero.behavioral.p23_mediator.before.TangledCheckoutPage.SubmitButton;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【角色自我介绍：中介者模式（班长 / 塔台调度员）的“考官测试间”】
 *
 * 这个测试类安排了两场下单页大比拼：
 * 1. 第 1 场（Before 反例）：没班长、控件互拉蜘蛛网，亲眼看选了一张 30 元券后，积分算成旧价 110、按钮还莫名灰掉；
 * 2. 第 2 场（After 正例）：请来班长 OrderPageMediator 统一调度，不管改同城地址、选 30 元券还是改偏远地址，
 *       运费 → 总价 → 积分 → 按钮永远井然有序、丝毫不差！
 */
class MediatorCheckoutTest {

    /**
     * 实验 1（旧版蜘蛛网惨案）：验证没有班长统一排顺序时，总价、积分和按钮直接打架不一致。
     */
    @Test
    void before_meshCouplingLeavesPointsAndSubmitInconsistent() {
        // ① 准备场景：造 4 个旧控件（商品原价 100 元 + 默认运费 10 元 = 110 元），并把它们像蜘蛛网一样硬绑死
        PriceWidget price = new PriceWidget(100.0);
        PointsWidget points = new PointsWidget();
        SubmitButton submit = new SubmitButton();
        CouponWidget coupon = new CouponWidget();
        coupon.wire(price, points, submit);

        // ② 触发操作：顾客开开心心选了一张减 30 元的优惠券
        coupon.selectCoupon(30.0);

        // ③ 断言验证（事故实锤！）：
        //    总价后来变成了 100 + 10 - 30 = 80.0 元，
        //    但积分却因为先被拉着算了一遍，停在旧价格 110 分（跟 80 元完全对不上！），
        //    更离谱的是提交按钮还被误关成了 false（灰掉不让买单）！
        assertEquals(80.0, price.getPayable());
        assertEquals(110, points.getEarnablePoints());
        assertNotEquals((int) price.getPayable(), points.getEarnablePoints());
        assertFalse(submit.isEnabled());
    }

    /**
     * 实验 2（请来班长统一调度）：验证 6 个互不相识的控件，在班长指挥下每次变动都严丝合缝。
     */
    @Test
    void after_mediatorKeepsAllComponentsConsistent() {
        // ① 准备场景：创建 6 个彼此完全不认识的独立同学（商品原价 100 元）
        CouponComponent coupon = new CouponComponent();
        AddressComponent address = new AddressComponent();
        ShippingComponent shipping = new ShippingComponent();
        PriceComponent price = new PriceComponent(100.0);
        PointsComponent points = new PointsComponent();
        SubmitButtonComponent submit = new SubmitButtonComponent();

        //    请出班长！班长构造时会把自己的电话号码塞给这 6 位同学（setMediator(this)），并做一次初始对齐
        new OrderPageMediator(coupon, address, shipping, price, points, submit);

        // ③ 断言验证（刚进页面时）：顾客还没填收货地址，班长先把“提交订单”按钮灰掉不让瞎点
        assertFalse(submit.isEnabled());

        // ② 触发操作（第 1 次动作：选同城地址 LOCAL）
        //    地址同学举手报班长 → 班长按顺序安排：运费 5.0 → 总价 100+5=105.0 → 积分 105 → 按钮亮绿灯！
        address.selectRegion("LOCAL");
        assertEquals(5.0, shipping.getShippingFee());
        assertEquals(105.0, price.getPayable());
        assertEquals(105, points.getEarnablePoints());
        assertTrue(submit.isEnabled());

        // ② 触发操作（第 2 次动作：选一张减 30 元的优惠券）
        //    优惠券同学举手报班长 → 班长按顺序安排：总价降成 105-30=75.0 → 积分跟着刷新成 75 → 按钮继续亮绿灯！
        coupon.selectCoupon(30.0);
        assertEquals(75.0, price.getPayable());
        assertEquals(75, points.getEarnablePoints());
        assertTrue(submit.isEnabled());

        // ② 触发操作（第 3 次动作：临时改寄到偏远地区 REMOTE）
        //    地址同学再次报班长 → 班长重新跑全套顺序：运费涨到 25.0 → 总价 100+25-30=95.0 → 积分同步变 95 → 按钮仍可用！
        address.selectRegion("REMOTE");
        assertEquals(25.0, shipping.getShippingFee());
        assertEquals(95.0, price.getPayable());
        assertEquals(95, points.getEarnablePoints());
        assertTrue(submit.isEnabled());
    }
}
