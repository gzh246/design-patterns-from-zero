package com.designpatterns.fromzero.katas.kata01_payment_strategy;

import com.designpatterns.fromzero.katas.kata01_payment_strategy.reference.PaymentReceipt;
import com.designpatterns.fromzero.katas.kata01_payment_strategy.reference.PaymentRequest;
import com.designpatterns.fromzero.katas.kata01_payment_strategy.reference.PaymentService;
import com.designpatterns.fromzero.katas.kata01_payment_strategy.reference.PaymentStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【第 1 关 · 参考答案体检单（验收 reference/）】
 * 这张考卷和 Kata01StarterAcceptanceTest 题目一模一样，用来证明 reference/ 的策略注册表解法
 * 能在“老渠道算费、大门统一防线、动态接入新渠道”三关全部拿满分！
 * 小贴士：下面每个带 @Test 标签的方法，都是一场独立的小剧场；
 * assertEquals 检查结果对不对得上，assertThrows 检查遇到坏数据时是不是如期拉响警报！
 */
class Kata01ReferenceAcceptanceTest {

    @Test
    void existingChannelsComputeExpectedFees() {
        // 故事 1（老渠道算账依然精准）：拆成独立策略类之后，支付宝、微信、银联算出的手续费分毫不差
        PaymentService service = new PaymentService();

        // 剧本 A：普通顾客支付宝付 1000 元 -> 收 0.6% 手续费即 6.0 元，状态 PAID（0.001 是允许的极小浮点误差）
        PaymentReceipt alipayNonVip = service.checkout(new PaymentRequest("ALIPAY", "ORD-101", 1000.0, false));
        assertEquals("ALIPAY", alipayNonVip.channel());
        assertEquals(6.0, alipayNonVip.fee(), 0.001);
        assertEquals("PAID", alipayNonVip.status());

        // 剧本 B：VIP 顾客偷懒输了小写 "alipay" -> 总台会自动转大写认出它，并给 VIP 免单手续费（0.0 元）
        PaymentReceipt alipayVip = service.checkout(new PaymentRequest("alipay", "ORD-102", 1000.0, true));
        assertEquals(0.0, alipayVip.fee(), 0.001);

        // 剧本 C：普通顾客微信付 500 元 -> 按 0.6% 计算刚好收 3.0 元手续费
        PaymentReceipt wechat = service.checkout(new PaymentRequest("WECHAT", "ORD-103", 500.0, false));
        assertEquals(3.0, wechat.fee(), 0.001);

        // 剧本 D：普通顾客银联付 1000 元 -> 按 0.3% 计算刚好收 3.0 元手续费
        PaymentReceipt unionPay = service.checkout(new PaymentRequest("UNIONPAY", "ORD-104", 1000.0, false));
        assertEquals(3.0, unionPay.fee(), 0.001);
    }

    @Test
    void invalidInputsAreRejectedAcrossAllChannels() {
        // 故事 2（总台门卫一视同仁）：以下 5 种捣乱输入，在进入任何具体支付策略前就全部被大门保安拦下，
        // 统统抛出 IllegalArgumentException（参数不合法异常）！
        PaymentService service = new PaymentService();

        // 情况 1：没递付款申请单（直接传 null）
        assertThrows(IllegalArgumentException.class, () -> service.checkout(null));
        // 情况 2：订单号是个空白字符串 " "（光敲空格不算填单号）
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(new PaymentRequest("ALIPAY", " ", 100.0, false)));
        // 情况 3：支付金额为 0 元（不允许免费白拿）
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(new PaymentRequest("ALIPAY", "ORD-105", 0.0, false)));
        // 情况 4（重点堵漏）：黑客传 -50 元银联单企图白嫖，如今也被总台入口统一拦住！
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(new PaymentRequest("UNIONPAY", "ORD-106", -50.0, false)));
        // 情况 5：渠道名留空 ""，总台明确报参数不合法，不会糊里糊涂流到后面的“未接入渠道”
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(new PaymentRequest("", "ORD-107", 50.0, false)));
    }

    @Test
    void supportsDynamicChannelRegistrationWithoutModifyingService() {
        // 故事 3（零改造接入数字人民币）：外部做好一个 DIGITAL_RMB 策略插头插进总台，总台一行代码不用改就能直接生效！
        PaymentService service = new PaymentService();

        // 现场用匿名内部类捏一个全新的“数字人民币”支付插头，规则是免手续费（0.0 元）
        service.registerStrategy(new PaymentStrategy() {
            @Override
            public String channelCode() {
                // 亮出新渠道招牌名
                return "DIGITAL_RMB";
            }

            @Override
            public PaymentReceipt pay(PaymentRequest request) {
                // 直接打印 0 手续费、已付款的小票
                return new PaymentReceipt(request.orderId(), "DIGITAL_RMB", request.amount(), 0.0, "PAID");
            }
        });

        // 查支持清单立刻多出 "DIGITAL_RMB"（证明清单是从 Map 动态读的，不是写死的！）
        assertTrue(service.supportedChannels().contains("DIGITAL_RMB"));
        // 顾客用小写 "digital_rmb" 买 299 元商品，核对小票的渠道、金额、0 手续费和状态全部正确！
        PaymentReceipt receipt = service.checkout(new PaymentRequest("digital_rmb", "ORD-201", 299.0, false));
        assertEquals("DIGITAL_RMB", receipt.channel());
        assertEquals(299.0, receipt.paidAmount(), 0.001);
        assertEquals(0.0, receipt.fee(), 0.001);
        assertEquals("PAID", receipt.status());
    }
}
