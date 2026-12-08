package com.designpatterns.fromzero.behavioral.p16_template_method;

import com.designpatterns.fromzero.behavioral.p16_template_method.after.AbstractPayService;
import com.designpatterns.fromzero.behavioral.p16_template_method.after.AlipayService;
import com.designpatterns.fromzero.behavioral.p16_template_method.after.HuabeiService;
import com.designpatterns.fromzero.behavioral.p16_template_method.after.WechatService;
import com.designpatterns.fromzero.behavioral.p16_template_method.before.DuplicatedAlipayService;
import com.designpatterns.fromzero.behavioral.p16_template_method.before.DuplicatedHuabeiService;
import com.designpatterns.fromzero.behavioral.p16_template_method.before.DuplicatedWechatService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【小实验场】用两场对比实验，亲眼看看“模板方法（爸爸贴封条的蛋糕总配方）”怎么堵住漏改事故！
 *
 * 实验 1：改造前大家各自手抄配方，结果花呗果然漏掉了“安全风控检查”；
 * 实验 2：改造后全员共用爸爸的 final pay() 总配方，风控一个不落，花呗还能顺便撒糖霜！
 */
class TemplateMethodPayTest {

    /** 实验 1：重现改造前的“抄配方漏改惨案”——三个渠道各写各的，花呗漏掉了安全风控。 */
    @Test
    void before_duplicatedSkeletonCausesHuabeiToBypassRiskCheck() {
        // 第 1 步：请出三个“各抄各的”旧支付渠道，分别模拟支付 200 元
        List<String> alipaySteps = new DuplicatedAlipayService().pay("ORD-101", 200.0);
        List<String> wechatSteps = new DuplicatedWechatService().pay("ORD-102", 200.0);
        List<String> huabeiSteps = new DuplicatedHuabeiService().pay("ORD-103", 200.0);

        // 第 2 步：对照检查每家走过的步骤清单
        // 支付宝记得加了安全风控检查（包含 RISK_CHECK）
        assertTrue(alipaySteps.contains("RISK_CHECK:ORD-101"));
        // 微信也记得加了安全风控检查（包含 RISK_CHECK）
        assertTrue(wechatSteps.contains("RISK_CHECK:ORD-102"));
        // 糟糕！花呗因为复制粘贴时被忘了，清单里压根没有 RISK_CHECK，直接绕过了风控！
        assertFalse(huabeiSteps.contains("RISK_CHECK:ORD-103"));
    }

    /** 实验 2：验证改造后的“爸爸贴封条总配方”——所有孩子必过风控，花呗还能用可选空位撒糖霜。 */
    @Test
    void after_abstractPayServiceEnforcesUnifiedSkeletonAndHook() {
        // 第 1 步：请出三个乖乖继承同一张总配方的支付渠道孩子（都能当成 AbstractPayService 来用）
        AbstractPayService alipay = new AlipayService();
        AbstractPayService wechat = new WechatService();
        AbstractPayService huabei = new HuabeiService();

        // 第 2 步：检查支付宝——按爸爸定死的顺序稳稳走完 6 步，不需要额外撒糖霜
        List<String> alipaySteps = alipay.pay("ORD-201", 200.0);
        assertEquals(List.of(
                "VALIDATE:ORD-201",              // 1. 爸爸管：检查金额大于 0
                "CREATE_PAY_ORDER:ORD-201",      // 2. 爸爸管：创建支付单
                "RISK_CHECK:ORD-201",            // 3. 爸爸管：安全风控检查
                "CALL_ALIPAY:ORD-201:200.0",     // 4. 孩子填空：放支付宝果酱（扣款）
                "HANDLE_CALLBACK:ORD-201",       // 5. 爸爸管：收支付回执
                "UPDATE_STATUS_PAID:ORD-201"     // 6. 爸爸管：改订单成已支付
        ), alipaySteps);

        // 第 3 步：检查微信——什么额外代码都没写，照样自动经过安全风控并完成微信扣款
        List<String> wechatSteps = wechat.pay("ORD-202", 300.0);
        assertTrue(wechatSteps.contains("RISK_CHECK:ORD-202"));
        assertTrue(wechatSteps.contains("CALL_WECHAT:ORD-202:300.0"));

        // 第 4 步：检查花呗——前 6 步和大家一模一样（风控一个不落），第 7 步自动触发专属“撒糖霜”步骤！
        List<String> huabeiSteps = huabei.pay("ORD-203", 500.0);
        assertEquals(List.of(
                "VALIDATE:ORD-203",
                "CREATE_PAY_ORDER:ORD-203",
                "RISK_CHECK:ORD-203",
                "CALL_HUABEI:ORD-203:500.0",
                "HANDLE_CALLBACK:ORD-203",
                "UPDATE_STATUS_PAID:ORD-203",
                "HOOK_HUABEI_INSTALLMENT_BILL:ORD-203" // 7. 花呗专属糖霜：生成分期账单！
        ), huabeiSteps);

        // 第 5 步：考验安全防线！有人想用花呗一次刷 100,000 元（超过了 50,000 元风控红线）
        // 因为风控写在爸爸贴封条的总配方里，花呗想躲也躲不掉，当场抛异常拦下！
        assertThrows(IllegalStateException.class, () -> huabei.pay("ORD-204", 100_000.0));
    }
}
