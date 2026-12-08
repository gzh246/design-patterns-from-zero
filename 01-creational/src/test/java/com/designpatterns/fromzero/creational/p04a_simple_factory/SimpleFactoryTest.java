package com.designpatterns.fromzero.creational.p04a_simple_factory;

import com.designpatterns.fromzero.creational.p04a_simple_factory.after.PaymentFactory;
import com.designpatterns.fromzero.creational.p04a_simple_factory.after.UnifiedPaymentOperations;
import com.designpatterns.fromzero.creational.p04a_simple_factory.before.ScatteredPaymentService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【教学演习场 #04上】简单工厂的 3 场对照实验。
 *
 * 第 1 场抓“复制粘贴 4 份 if-else 导致能付款不能退款”的现行；
 * 第 2 场验证把派人逻辑收进 PaymentFactory 唯一车间后，4 个柜台全部自动打通；
 * 第 3 场戳破简单工厂的天花板——加新渠道还得回来改车间源码，自然引出下一课“工厂方法”。
 */
class SimpleFactoryTest {

    // ==================== 第 1 场戏：抓散装代码现行（数字人民币能付款，却退不了款！） ====================
    @Test
    void before_scatteredCreationCausesDigitalRmbRefundFailure() {
        // ① 准备场景：搬出把 if-else 抄了 4 份的旧收银系统
        ScatteredPaymentService service = new ScatteredPaymentService();

        // ② 触发 + ③ 验货（记得改的那 2 个柜台）：客人用数字人民币付 99 块、查状态，表面上顺顺当当
        assertEquals("DIGITAL_RMB_PAY:99.0", service.checkout("digital_rmb", 99.0));
        assertEquals("STATUS_OK:digital_rmb", service.queryStatus("digital_rmb"));

        // ② 触发 + ③ 验货（漏改的那 2 个柜台）：客人想退 99 块时当场爆炸报错，财务对账也跟着崩！
        IllegalArgumentException refundEx = assertThrows(
                IllegalArgumentException.class,
                () -> service.refund("digital_rmb", 99.0)
        );
        // 确认错误信息里正是因为不认识 "digital_rmb" 才翻的车
        assertTrue(refundEx.getMessage().contains("digital_rmb"));

        // 晚上财务拿 digital_rmb 去对账，同样一秒报错
        assertThrows(IllegalArgumentException.class, () -> service.reconcile("digital_rmb"));
    }

    // ==================== 第 2 场戏：好代码大体检（唯一工厂车间一改，4 个柜台全线贯通） ====================
    @Test
    void after_paymentFactoryCentralizesCreationAcrossAllOperations() {
        // ① 准备场景：搬出把“派人”全交给 PaymentFactory 车间后的清爽业务柜台
        UnifiedPaymentOperations operations = new UnifiedPaymentOperations();

        // ② 触发 + ③ 验货：车间名册里加上 digital_rmb 后，下单、退款、对账、查状态一个不落全部跑通！
        assertEquals("DIGITAL_RMB_PAY:99.0", operations.checkout("digital_rmb", 99.0));
        assertEquals("DIGITAL_RMB_REFUND:99.0", operations.refund("digital_rmb", 99.0));
        assertEquals("RECONCILED:digital_rmb", operations.reconcile("digital_rmb"));
        assertEquals("STATUS_OK:digital_rmb", operations.queryStatus("digital_rmb"));
    }

    // ==================== 第 3 场戏：戳破简单工厂的天花板（给下一课“工厂方法”埋伏笔） ====================
    @Test
    void after_simpleFactoryStillRequiresEditingFactoryForNewType() {
        // ① 场景 + ② 触发 + ③ 验货：
        // 如果明天老板要接海外的 "paypal"，因为简单工厂里写死了 if-else，
        // 不回来撬开 PaymentFactory.create() 的源码改代码，工厂直接两手一摊报错——这就是它的天花板！
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> PaymentFactory.create("paypal")
        );
        assertTrue(ex.getMessage().contains("paypal"));
    }
}
