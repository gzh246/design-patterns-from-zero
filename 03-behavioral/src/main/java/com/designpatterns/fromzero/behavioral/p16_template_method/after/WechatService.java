package com.designpatterns.fromzero.behavioral.p16_template_method.after;

/**
 * 【角色自我介绍】我是改造后的“微信支付孩子”（具体子类之二）。
 *
 * 生活比喻：和支付宝兄弟一样，我直接照着爸爸贴好封条的蛋糕总配方走，
 * 只要填好“放微信果酱”这一行就行，风控检查一步也不会少，也不需要撒糖霜。
 */
public class WechatService extends AbstractPayService {

    @Override
    protected String doPay(String orderId, double amount) {
        // 填上微信专属的扣款步骤，其余检查和收尾全由父类稳稳兜底
        return "CALL_WECHAT:" + orderId + ":" + amount;
    }
}
