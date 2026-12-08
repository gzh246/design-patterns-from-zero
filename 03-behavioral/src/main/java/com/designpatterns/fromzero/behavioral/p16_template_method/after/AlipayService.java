package com.designpatterns.fromzero.behavioral.p16_template_method.after;

/**
 * 【角色自我介绍】我是改造后的“支付宝孩子”（具体子类之一）。
 *
 * 生活比喻：爸爸的蛋糕总配方已经把备料、风控、装盒全包了，
 * 我只用专心填上中间“放支付宝果酱”这一个空位！
 * 因为不需要额外撒糖霜，连可选扩展空位都不用写，代码短得像一张便利贴！
 */
public class AlipayService extends AbstractPayService {

    @Override
    protected String doPay(String orderId, double amount) {
        // 只写支付宝自己专属的扣款动作，其他 5 步安全流程全自动继承爸爸的！
        return "CALL_ALIPAY:" + orderId + ":" + amount;
    }
}
