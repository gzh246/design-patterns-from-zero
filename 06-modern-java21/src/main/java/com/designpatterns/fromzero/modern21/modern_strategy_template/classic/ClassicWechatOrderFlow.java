package com.designpatterns.fromzero.modern21.modern_strategy_template.classic;

/**
 * 【老写法：微信下单流水线子类】
 * 和旁边的 ClassicAlipayOrderFlow 几乎长得一模一样，唯一区别只是字符串换成了 PAY_WECHAT——
 * 这就是传统继承式模板方法在简单步骤下最让人头疼的“小类泛滥”问题。
 */
public class ClassicWechatOrderFlow extends ClassicAbstractOrderFlow {
    @Override
    protected void doPay(String orderId) {
        // 往父类的工作记录本里记一笔：这张订单走了微信支付扣款
        recordStep("PAY_WECHAT:" + orderId);
    }
}
