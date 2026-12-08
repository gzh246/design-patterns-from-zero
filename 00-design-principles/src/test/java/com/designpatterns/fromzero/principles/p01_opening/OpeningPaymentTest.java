package com.designpatterns.fromzero.principles.p01_opening;

import com.designpatterns.fromzero.principles.p01_opening.after.AlipayMethod;
import com.designpatterns.fromzero.principles.p01_opening.after.HuabeiMethod;
import com.designpatterns.fromzero.principles.p01_opening.after.PaymentMethod;
import com.designpatterns.fromzero.principles.p01_opening.after.PaymentProcessor;
import com.designpatterns.fromzero.principles.p01_opening.after.PaymentReceipt;
import com.designpatterns.fromzero.principles.p01_opening.after.PaymentRequest;
import com.designpatterns.fromzero.principles.p01_opening.after.UnionPayMethod;
import com.designpatterns.fromzero.principles.p01_opening.after.WechatPayMethod;
import com.designpatterns.fromzero.principles.p01_opening.before.MonolithicPaymentProcessor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【开篇对比小实验】亲眼对比“改之前（巨无霸 if-else）”和“改之后（插件式收银台）”。
 * 咱们用两个自动化小测试演一场戏：老板突然要求上线新渠道“先用后付（PAY_LATER）”，看看两边谁更从容！
 * 小提示：@Test 是给测试引擎贴的标签，意思是“下面这个方法是一个可以一键点击运行的小实验”。
 */
class OpeningPaymentTest {

    // 实验 1：演一演“改造前（Before）”——想加“先用后付”，如果不拆开改老代码，当场就歇菜！
    @Test
    void before_addingPayLaterRequiresModifyingMonolithAndFailsByDefault() {
        // 剧情开始：咱们先把老版本那个“一锅炖”的巨无霸收银台搬出来
        MonolithicPaymentProcessor processor = new MonolithicPaymentProcessor();

        // 第一幕：先来个老客户——VIP 顾客（true）用支付宝买 600 元商品，按老规矩超过 500 应该免手续费
        String alipayReceipt = processor.processPayment("ALIPAY", "ORD-001", 600.0, true);
        // assertTrue 就像严格质检员：“我检查下面这句话必须为真，否则立刻亮红灯！”
        // 检查小票里确实写着支付宝付了 ORD-001 这笔单子
        assertTrue(alipayReceipt.contains("ALIPAY_PAID:ORD-001"));
        // 再检查小票里确实写着手续费为 0.0 元（老功能本身是通的）
        assertTrue(alipayReceipt.contains("fee=0.0"));

        // 第二幕：新需求来了！不改老代码，直接让巨无霸收一笔“先用后付（PAY_LATER）”的 299 元订单
        // assertThrows 就像预言家：“我赌下面这行代码一定会抛出 UnsupportedOperationException 报错！”
        UnsupportedOperationException ex = assertThrows(
                UnsupportedOperationException.class,
                () -> processor.processPayment("PAY_LATER", "ORD-002", 299.0, false)
        );
        // 果然报错了！而且报错话术里清清楚楚写着不认识 PAY_LATER——证明老代码不拆源码根本扩展不动！
        assertTrue(ex.getMessage().contains("PAY_LATER"));
    }

    // 实验 2：演一演“改造后（After）”——插上新插件就能收“先用后付”，老收银台和老渠道一行源码都不用动！
    @Test
    void after_addingPayLaterRequiresZeroEditsToExistingProcessorOrChannels() {
        // 剧情反转：咱们换上改良版收银台，开店时把 4 个老支付插件像插 U 盘一样放进去
        PaymentProcessor processor = new PaymentProcessor(List.of(
                // 老插件 1：支付宝
                new AlipayMethod(),
                // 老插件 2：微信支付
                new WechatPayMethod(),
                // 老插件 3：银联支付
                new UnionPayMethod(),
                // 老插件 4：花呗支付
                new HuabeiMethod()
        ));

        // 第一幕：同样让 VIP 顾客用支付宝付 600 元，先递进去一张塑封好的付款请求小卡片（PaymentRequest）
        PaymentReceipt alipay = processor.pay(new PaymentRequest("ALIPAY", "ORD-001", 600.0, true));
        // assertEquals 就像天平：左边写“咱们期待的结果”，右边写“程序实际算出的结果”，两边必须一模一样！
        // 确认支付宝 VIP 免手续费的老福利照常工作（手续费 0.0 元）
        assertEquals(0.0, alipay.fee());
        // 确认小票状态稳稳写着 "PAID"（已支付）
        assertEquals("PAID", alipay.status());

        // 第二幕：老板又要加“先用后付”！咱们现场按 PaymentMethod 统一合同临时捏一个新插件（Java 叫匿名内部类）
        // 注意看：全程没有碰 PaymentProcessor，也没有碰支付宝/微信/银联/花呗的任何一行代码！
        PaymentMethod payLater = new PaymentMethod() {
            @Override
            public String channelCode() {
                // 新插件自报家门：我的代号叫 "PAY_LATER"
                return "PAY_LATER";
            }

            @Override
            public double executePay(PaymentRequest request) {
                // 新插件的算费规矩：先用后付暂免手续费，收 0.0 元
                return 0.0;
            }
        };
        // 把新插件登记到收银台通讯录里，像插上新电器一样即插即用
        processor.register(payLater);

        // 第三幕：让普通顾客（false）用新上线的“先用后付”买一件 299 元的商品
        PaymentReceipt payLaterReceipt = processor.pay(new PaymentRequest("PAY_LATER", "ORD-002", 299.0, false));

        // 最后验货时间！一项一项拿天平核对新打印出来的回执小票：
        // 确认小票上的支付渠道正是 "PAY_LATER"
        assertEquals("PAY_LATER", payLaterReceipt.channel());
        // 确认小票上的付款金额正是 299.0 元
        assertEquals(299.0, payLaterReceipt.amount());
        // 确认订单已经顺利流转成已支付（"PAID"）
        assertEquals("PAID", payLaterReceipt.status());
        // 确认流水账本里不多不少正好 4 条记录（支付宝和先用后付各记了 1 条回调 + 1 条改状态 = 4 条）
        assertEquals(4, processor.getAuditLogs().size());
    }
}
