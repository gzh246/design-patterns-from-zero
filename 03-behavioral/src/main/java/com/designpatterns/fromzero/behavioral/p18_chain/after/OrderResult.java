package com.designpatterns.fromzero.behavioral.p18_chain.after;

import java.util.List;

/**
 * 【角色自我介绍】我是安检最终发出的“入园放行票 / 拦截通知条”（下单结果只读卡片）。
 *
 * 生活比喻：不管你是顺顺利利穿过所有安检门拿到“下单成功”门票，
 * 还是半路被某道门当场拦下说“不准进！”，最后都会收到这样一张结果卡片，
 * 上面清楚印着：成没成功、具体原因、正式订单号，以及一路盖过哪些门的安检戳。
 */
public record OrderResult(boolean success, String message, String orderId, List<String> executedSteps) {

    /** 快捷开一张绿色“通关放行票”：全部安检门都通过后，正式生成订单号！ */
    public static OrderResult ok(String orderId, List<String> executedSteps) {
        return new OrderResult(true, "下单成功", orderId, executedSteps);
    }

    /** 快捷开一张红色“拦人通知条”：哪道门查出问题就立刻填上原因，订单号留空（null）。 */
    public static OrderResult fail(String message, List<String> executedSteps) {
        return new OrderResult(false, message, null, executedSteps);
    }
}
