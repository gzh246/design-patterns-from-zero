package com.designpatterns.fromzero.structural.p08_adapter.after;

/**
 * 【角色自我介绍 · 适配器重构版】嗨，我就是“国外酒店墙上的异形电源插座”（外部快递工具，源码锁死改不动）！
 * 我和咱家 Shipping 有 3 处对不上：方法名是 createDelivery、要填 DeliveryRequest 表格、返回 DeliveryResult 盒子。
 * 墙拆不了没关系，套个“电源转接头”（SunxindaAdapter）在外面，一切迎刃而解！
 */
public class SunxindaClient {
    public DeliveryResult createDelivery(DeliveryRequest request) {
        // 顺心达自己的严格安检第 1 关：表格为空、地址为空或只有空格，立刻拒收报错
        if (request == null || request.getReceiverAddress() == null || request.getReceiverAddress().isBlank()) {
            throw new IllegalArgumentException("receiverAddress must not be blank");
        }
        // 顺心达自己的严格安检第 2 关：包裹重量必须大于 0，不然也没法寄
        if (request.getParcelWeight() <= 0) {
            throw new IllegalArgumentException("parcelWeight must be positive");
        }
        // 真正干活：按顺心达内部算法算出 "SXD-地址长度-重量×100" 的运单号
        String trackingNo = "SXD-" + request.getReceiverAddress().length() + "-" + (int) Math.round(request.getParcelWeight() * 100);
        // 把单号塞进顺心达专属回执盒，交给外面的转接头去拆包
        return new DeliveryResult(trackingNo);
    }
}
