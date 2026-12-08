package com.designpatterns.fromzero.structural.p12_bridge;

import com.designpatterns.fromzero.structural.p12_bridge.after.AlipayChannel;
import com.designpatterns.fromzero.structural.p12_bridge.after.InstallmentPayment;
import com.designpatterns.fromzero.structural.p12_bridge.after.InstantPayment;
import com.designpatterns.fromzero.structural.p12_bridge.after.PayChannel;
import com.designpatterns.fromzero.structural.p12_bridge.after.Payment;
import com.designpatterns.fromzero.structural.p12_bridge.after.PreAuthPayment;
import com.designpatterns.fromzero.structural.p12_bridge.after.WechatChannel;
import com.designpatterns.fromzero.structural.p12_bridge.before.LegacyPaymentRouter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【故事剧场 · 桥接模式】“遥控器和电视焊死成一体机（乘法 M×N）” vs “遥控器电视分开造、中间架座桥（加法 M+N）”！
 * 下面 3 场戏带你亲眼见证：桥接模式怎么把疯狂膨胀的类数量瞬间打回轻松的加法！
 */
class BridgePatternTest {

    /**
     * 【第 1 场戏 · 事故现场】旧商场靠 M×N 焊死一体机硬撑，任何一边加新成员立刻卡壳！
     */
    @Test
    void before_inheritanceCouplesModeAndChannelIntoMxNExplosion() {
        // 请出旧版一体机配货员（手里只有提前焊死的 3×2=6 个交叉子类）
        LegacyPaymentRouter router = new LegacyPaymentRouter();

        // 对照实验：顾客要“即时 + 支付宝”，刚好仓库里焊好了 InstantAlipay，勉强付钱成功
        String receipt = router.resolve("INSTANT", "ALIPAY").pay("ORD-1", 100.0);
        // 考官核对凭证里带有 INSTANT@ALIPAY
        assertTrue(receipt.contains("INSTANT@ALIPAY"));

        // 爆炸 1（电视轨道加 1 个新品牌）：接入银联 UNIONPAY，没一口气新造 3 个交叉子类，当场报错罢工！
        UnsupportedOperationException channelEx = assertThrows(
                UnsupportedOperationException.class,
                () -> router.resolve("INSTANT", "UNIONPAY")
        );
        // 核对报错信息，元凶正是“M×N 继承类爆炸”
        assertTrue(channelEx.getMessage().contains("M×N"));

        // 爆炸 2（遥控器轨道加 1 种新款式）：推出“刷脸支付 FACE_SCAN”，没给每个渠道补子类，照样崩溃！
        assertThrows(
                UnsupportedOperationException.class,
                () -> router.resolve("FACE_SCAN", "WECHAT")
        );
    }

    /**
     * 【第 2 场戏 · 拆开架桥真自由】遥控器（Payment）和电视（PayChannel）任意配对连上桥！
     */
    @Test
    void after_paymentModesAndChannelsCombineFreelyViaBridge() {
        // 现场搭 3 组不同配对：即时×支付宝、3 期分期×微信、预授权×支付宝
        Payment instantAlipay = new InstantPayment(new AlipayChannel());
        Payment installmentWechat = new InstallmentPayment(new WechatChannel(), 3);
        Payment preAuthAlipay = new PreAuthPayment(new AlipayChannel());

        // 分别按下 3 个组合的付款键
        List<String> instantSteps = instantAlipay.pay("ORD-1", 100.0);
        List<String> steps = installmentWechat.pay("ORD-2", 300.0);
        List<String> preAuthSteps = preAuthAlipay.pay("ORD-3", 500.0);

        // 考官验收 1（即时×支付宝）：一步到位，直接走支付宝扣走 100.00 元
        assertEquals(List.of("INSTANT:ALIPAY_TRANSFER(ORD-1, 100.00)"), instantSteps);
        // 考官验收 2（分期×微信）：300 元拆成 3 期，第 1 期通过微信划走 100.00 元
        assertEquals(3, steps.size());
        assertTrue(steps.get(0).contains("INSTALLMENT[1/3]:WECHAT_TRANSFER(ORD-2, 100.00)"));
        // 考官验收 3（预授权×支付宝）：精准走完 2 步——先冻结（FREEZE）再扣款（CAPTURE）！
        assertEquals(2, preAuthSteps.size());
        assertTrue(preAuthSteps.get(0).startsWith("PRE_AUTH_FREEZE[ALIPAY]"));
        assertTrue(preAuthSteps.get(1).startsWith("PRE_AUTH_CAPTURE:ALIPAY_TRANSFER"));
    }

    /**
     * 【第 3 场戏 · 乘法变加法高光时刻】新加 1 台银联电视 + 新加 1 款刷脸遥控器，老代码统统零修改！
     */
    @Test
    void after_addingNewChannelAndNewModeRequiresOnlyMPlusNClasses() {
        // === 渠道轨道只需 +1 个类：现场造一台全新的“银联电视” PayChannel ===
        PayChannel unionPay = new PayChannel() {
            @Override
            public String channelCode() {
                // 报出新品牌名号：银联
                return "UNIONPAY";
            }

            @Override
            public String transfer(String orderId, double amount) {
                // 按银联格式输出转账凭证
                return "UNIONPAY_TRANSFER(" + orderId + ", " + String.format("%.2f", amount) + ")";
            }
        };

        // 马上拿老遥控器（3 期分期）连上新银联电视：600 元拆 3 期，每期 200 元丝滑扣款！
        Payment installmentUnion = new InstallmentPayment(unionPay, 3);
        List<String> unionSteps = installmentUnion.pay("ORD-4", 600.0);
        // 考官验货：一共 3 期，第 3 期（下标 2）准确通过银联划走 200.00 元！
        assertEquals(3, unionSteps.size());
        assertTrue(unionSteps.get(2).contains("UNIONPAY_TRANSFER(ORD-4, 200.00)"));

        // === 模式轨道也只需 +1 个类：造一款“刷脸支付”新遥控器，直接就能同时遥控老微信和新银联！ ===
        Payment faceScanWechat = new Payment(new WechatChannel()) {
            @Override
            public List<String> pay(String orderId, double amount) {
                // 顺着父类架好的桥 channel 把钱划走，贴上 FACE_SCAN 标签
                return List.of("FACE_SCAN:" + channel.transfer(orderId, amount));
            }
        };
        Payment faceScanUnion = new Payment(unionPay) {
            @Override
            public List<String> pay(String orderId, double amount) {
                // 同样顺着桥连到刚刚新造的银联渠道
                return List.of("FACE_SCAN:" + channel.transfer(orderId, amount));
            }
        };

        // 考官验收最终战果：刷脸×微信、刷脸×银联统统一次跑通！乘法彻底降维成加法（M + N）！
        assertEquals(List.of("FACE_SCAN:WECHAT_TRANSFER(ORD-5, 88.00)"), faceScanWechat.pay("ORD-5", 88.0));
        assertEquals(List.of("FACE_SCAN:UNIONPAY_TRANSFER(ORD-6, 99.00)"), faceScanUnion.pay("ORD-6", 99.0));
    }
}
