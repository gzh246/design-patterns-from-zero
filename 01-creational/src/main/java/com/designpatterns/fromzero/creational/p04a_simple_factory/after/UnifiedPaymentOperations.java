package com.designpatterns.fromzero.creational.p04a_simple_factory.after;

/**
 * 【正确示范·清爽的业务柜台（重构后）】统一支付业务操作类（UnifiedPaymentOperations）。
 *
 * 看看和反例 ScatteredPaymentService 的天壤之别：
 * 以前每个柜台都要写十几行 if-else 自己找人；现在 4 个柜台全部只操心“让收银员干活”，
 * 需要谁就直接冲 PaymentFactory 车间喊一嗓子，代码瞬间瘦身成一行，再也不怕漏改！
 */
public class UnifiedPaymentOperations {

    // 1 号柜台（下单收款）：向车间要一个收银员 -> 直接让他收钱
    public String checkout(String payType, double amount) {
        return PaymentFactory.create(payType).pay(amount);
    }

    // 2 号柜台（办理退款）：向同一个车间要收银员 -> 直接让他退钱（绝不会再漏掉数字人民币！）
    public String refund(String payType, double amount) {
        return PaymentFactory.create(payType).refund(amount);
    }

    // 3 号柜台（晚上对账）：领出收银员 -> 让他报出工牌名完成对账
    public String reconcile(String payType) {
        return "RECONCILED:" + PaymentFactory.create(payType).channelName();
    }

    // 4 号柜台（查询状态）：领出收银员 -> 让他报出工牌名确认渠道正常
    public String queryStatus(String payType) {
        return "STATUS_OK:" + PaymentFactory.create(payType).channelName();
    }
}
