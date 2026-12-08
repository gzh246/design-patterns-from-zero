package com.designpatterns.fromzero.modern21.modern_strategy_template.classic;

/**
 * 【老写法：支付宝下单流水线子类】
 * 只为了往父类流水线的第 2 步里填一行“用支付宝付钱”，就必须专门写一个子类文件去继承父类。
 * 要是以后接入 20 家银行支付，就得建 20 个长得几乎一模一样的小子类！
 */
public class ClassicAlipayOrderFlow extends ClassicAbstractOrderFlow {
    @Override
    protected void doPay(String orderId) {
        // 往父类的工作记录本里记一笔：这张订单走了支付宝扣款
        recordStep("PAY_ALIPAY:" + orderId);
    }
}
