package com.designpatterns.fromzero.katas.kata01_payment_strategy;

import com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentReceipt;
import com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentRequest;
import com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentService;
import com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 【第 1 关 · 案发现场取证本（坏味道复现测试）】
 * 这个测试是给“还没动手修之前的 starter/”拍 X 光片的，所以默认执行 mvn test 时它会通过！
 * 它的任务就是当场抓现行，证明老收银台确实存在“不认新渠道”和“银联放行负数金额”这两个大窟窿。
 */
class Kata01StarterSmellTest {

    @Test
    void baselineChannelsWorkInStarter() {
        // 故事 1（正常买单能跑通）：普通顾客拿支付宝买 1000 元东西，老代码确实能算出 6 元手续费并打票。
        // 这说明“烂代码平时看起来也能用”，真正的地雷往往藏在扩展新功能和异常边界里！
        PaymentService service = new PaymentService();
        PaymentReceipt receipt = service.checkout(new PaymentRequest("ALIPAY", "ORD-001", 1000.0, false));
        // 0.001 是允许的极小小数误差（因为电脑存小数偶尔会有 0.00000001 的毛刺）
        assertEquals(6.0, receipt.fee(), 0.001);
        assertEquals("PAID", receipt.status());
    }

    @Test
    void reproducesHardcodedIfElseSmellAndMissingValidation() {
        PaymentService service = new PaymentService();

        // 故事 2（新渠道被拒之门外）：老板新签了“数字人民币 DIGITAL_RMB”，
        // 我们现场捏了一个新策略插头，兴冲冲调 registerStrategy 递给老收银台。
        service.registerStrategy(new PaymentStrategy() {
            @Override
            public String channelCode() {
                // 这个新插头的招牌名字叫 "DIGITAL_RMB"
                return "DIGITAL_RMB";
            }

            @Override
            public PaymentReceipt pay(PaymentRequest request) {
                // 数字人民币免手续费（0.0 元），直接打“已付款”小票
                return new PaymentReceipt(request.orderId(), "DIGITAL_RMB", request.amount(), 0.0, "PAID");
            }
        });
        // 结果打脸 1：老收银台的名单写死了，根本查不到刚刚注册的数字人民币（assertFalse 期待“不包含”）
        assertFalse(service.supportedChannels().contains("DIGITAL_RMB"));
        // 结果打脸 2：真拿数字人民币买 200 元东西时，老代码直接甩脸报错（assertThrows 确认它确实抛了异常）
        assertThrows(UnsupportedOperationException.class,
                () -> service.checkout(new PaymentRequest("DIGITAL_RMB", "ORD-002", 200.0, false)));

        // 故事 3（黑客白嫖漏洞）：坏人假装用银联付 -100 元，因为银联分支当年复制粘贴时漏了金额检查，
        // 老收银台居然真让这笔 -100 元的订单付款成功了，商店平白倒贴钱！
        PaymentReceipt negativeOrder = service.checkout(new PaymentRequest("UNIONPAY", "ORD-003", -100.0, false));
        // 取证确认：小票上的实付金额居然真的是 -100.0，实锤有大洞！
        assertEquals(-100.0, negativeOrder.paidAmount(), 0.001);
    }
}
