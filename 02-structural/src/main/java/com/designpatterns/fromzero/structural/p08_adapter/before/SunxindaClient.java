package com.designpatterns.fromzero.structural.p08_adapter.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是外来快递“顺心达”给的成品工具包，就像国外酒店墙上改不动的异形插座！
 * 我和咱家 Shipping 有 3 处对不上：没实现 Shipping、方法叫 createDelivery 且要填表、返回结果还套了个盒子。
 */
public class SunxindaClient {
    public DeliveryResult createDelivery(DeliveryRequest request) {
        // 先检查表格有没有漏填：没交表、地址是空的或者全是空格，顺心达直接发火拒绝接单
        if (request == null || request.getReceiverAddress() == null || request.getReceiverAddress().isBlank()) {
            throw new IllegalArgumentException("receiverAddress must not be blank");
        }
        // 再检查重量合不合理：0 公斤或负数的包裹不可能存在，也直接拒收报错
        if (request.getParcelWeight() <= 0) {
            throw new IllegalArgumentException("parcelWeight must be positive");
        }
        // 校验都通过了，按顺心达自己的规矩生成 "SXD-地址字数-重量(克/10)" 格式的单号
        String trackingNo = "SXD-" + request.getReceiverAddress().length() + "-" + (int) Math.round(request.getParcelWeight() * 100);
        // 顺心达的怪脾气：必须把单号装进 DeliveryResult 盒子才肯交出去
        return new DeliveryResult(trackingNo);
    }
}
