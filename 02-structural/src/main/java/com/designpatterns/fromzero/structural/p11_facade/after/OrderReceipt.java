package com.designpatterns.fromzero.structural.p11_facade.after;

/**
 * 【角色自我介绍 · 门面重构版】嗨，我是按下“一键下单按钮”后吐出来的“整齐购物小票”！
 * 以前你手动调 4 个部门，得满手抓着支付流水、快递单号、积分数字各种零碎纸条；
 * 现在门面帮你在幕后全办妥后，把这 4 项结果整整齐齐印在我这张小票（Java record，不可涂改）上一次交给你！
 */
public record OrderReceipt(
        String orderId,
        String transactionId,
        String trackingNo,
        int grantedPoints
) {
}
