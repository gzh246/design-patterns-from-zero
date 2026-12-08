package com.designpatterns.fromzero.principles.p01_opening.after;

/**
 * 【付款申请小卡片】专门用来打包“一次付款需要的所有信息”，方便在不同类之间递来递去。
 * 什么是 record（记录类，Java 16+ 新语法）？
 * 你可以把它当成“一张只装数据的塑封小卡片”：装好 4 项数据后就不能随便涂改，
 * Java 还会自动帮它配好读数据的方法（比如 request.amount() 拿金额），省得咱们手写一大堆模板代码。
 */
// 卡片上写着 4 件事：支付渠道名、订单号、付款金额、是不是 VIP 顾客
public record PaymentRequest(String channel, String orderId, double amount, boolean vipUser) {
}
