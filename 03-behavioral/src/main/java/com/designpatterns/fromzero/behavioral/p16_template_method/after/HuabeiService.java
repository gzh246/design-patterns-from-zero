package com.designpatterns.fromzero.behavioral.p16_template_method.after;

import java.util.List;

/**
 * 【角色自我介绍】我是改造后的“花呗孩子”（不仅填果酱空位，还爱撒糖霜的子类）。
 *
 * 生活比喻：以前手抄配方时我最容易漏掉安全风控，现在直接跟着爸爸的总配方走，
 * 风控大门自动帮我守着，再也不会漏检！而且我顺便用上了爸爸留的可选“撒糖霜空位”，
 * 付完钱后额外生成一份分期账单。
 */
public class HuabeiService extends AbstractPayService {

    @Override
    protected String doPay(String orderId, double amount) {
        // 必填空位（放花呗果酱）：只写花呗自己的扣款动作
        return "CALL_HUABEI:" + orderId + ":" + amount;
    }

    @Override
    protected void afterPayHook(String orderId, List<String> steps) {
        // 可选扩展步（撒一把糖霜）：花呗付完钱还要多出一条“生成分期账单”，支付宝和微信不写就不撒
        steps.add("HOOK_HUABEI_INSTALLMENT_BILL:" + orderId);
    }
}
