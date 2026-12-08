package com.designpatterns.fromzero.creational.p04b_factory_method;

import com.designpatterns.fromzero.creational.p04b_factory_method.after.DigitalRmbFactory;
import com.designpatterns.fromzero.creational.p04b_factory_method.after.DigitalRmbPayService;
import com.designpatterns.fromzero.creational.p04b_factory_method.after.PayFactory;
import com.designpatterns.fromzero.creational.p04b_factory_method.after.PayService;
import com.designpatterns.fromzero.creational.p04b_factory_method.after.PaymentDispatcher;
import com.designpatterns.fromzero.creational.p04b_factory_method.before.RigidSimpleFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【教学演习场 #04下】工厂方法模式的 2 场对比实验。
 *
 * 第 1 场戳穿“僵硬简单工厂”的痛点：不撬开老代码改 if-else，新渠道死活接不进来；
 * 第 2 场演示“专属小车间 + 前台登记花名册”的威力：不管加数字人民币还是临时加个海外 PayPal，
 * 老代码一行不改，直接登记就能收款！
 */
class FactoryMethodTest {

    // ==================== 第 1 场戏：抓僵硬简单工厂的痛点（不改老代码就接不了新渠道） ====================
    @Test
    void before_rigidSimpleFactoryCannotExtendWithoutModifyingExistingCode() {
        // ① 准备 + ② 触发 + ③ 验货（老渠道）：名单里写死过的支付宝能正常收 50 块
        assertEquals("ALIPAY:50.0", RigidSimpleFactory.create("alipay").pay(50.0));

        // ② 触发 + ③ 验货（新渠道）：只要不回头修改 RigidSimpleFactory 里的 if-else，数字人民币立刻吃闭门羹报错！
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> RigidSimpleFactory.create("digital_rmb")
        );
        // 确认报错原因确实是“没在老工厂里硬编码注册 digital_rmb”
        assertTrue(ex.getMessage().contains("digital_rmb"));
    }

    // ==================== 第 2 场戏：好代码大体检（零改动老代码，随手接入数字人民币和海外 PayPal！） ====================
    @Test
    void after_addingDigitalRmbAndNewChannelRequiresZeroEditsToExistingFactories() {
        // ① 布置舞台：开一个自带国内老三样（支付宝、微信、银联）专属车间的前台总调度台
        PaymentDispatcher dispatcher = PaymentDispatcher.withDefaultDomesticFactories();

        // ② 触发 + ③ 验货（原有老渠道）：老三样各收 100 块，全都稳稳跑通
        assertEquals("ALIPAY:100.0", dispatcher.pay("alipay", 100.0));
        assertEquals("WECHAT:100.0", dispatcher.pay("wechat", 100.0));
        assertEquals("UNIONPAY:100.0", dispatcher.pay("unionpay", 100.0));

        // ① 扩展第 1 步（接入数字人民币）：直接把新建的 DigitalRmbFactory 送到前台登记，老代码一行不动！
        dispatcher.register(new DigitalRmbFactory());
        // ② 触发 + ③ 验货：马上就能用数字人民币收 128 块，而且车间造出来的确实是 DigitalRmbPayService 本尊
        assertEquals("DIGITAL_RMB:128.0", dispatcher.pay("digital_rmb", 128.0));
        assertTrue(new DigitalRmbFactory().create() instanceof DigitalRmbPayService);

        // ① 扩展第 2 步（模拟海外团队临时接入 PayPal）：
        // 下面用“匿名内部类”现场临时搭一个 PayPal 专属小车间，连单独建文件都省了，用来证明彻底解耦！
        PayFactory testLocalPayPalFactory = new PayFactory() {
            // 挂上自家招牌名 "paypal"
            @Override
            public String payType() {
                return "paypal";
            }

            // 现场造一位临时 PayPal 收银员
            @Override
            public PayService create() {
                return new PayService() {
                    @Override
                    public String pay(double amount) {
                        return "PAYPAL:" + amount;
                    }

                    @Override
                    public String channelName() {
                        return "paypal";
                    }
                };
            }
        };
        // ② 触发：把临时搭好的 PayPal 小车间注册进前台花名册
        dispatcher.register(testLocalPayPalFactory);
        // ③ 验货：总调度台立刻就能用 PayPal 收 256 块——老工厂和调度台一行代码没改，这就是开闭原则！
        assertEquals("PAYPAL:256.0", dispatcher.pay("paypal", 256.0));
    }
}
