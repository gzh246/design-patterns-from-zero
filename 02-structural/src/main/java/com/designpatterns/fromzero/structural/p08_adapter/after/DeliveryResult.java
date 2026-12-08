package com.designpatterns.fromzero.structural.p08_adapter.after;

/**
 * 【角色自我介绍 · 适配器重构版】嗨，我还是顺心达发货后给的“回执小盒子”！
 * 我依然是别人家改不动的外部类，但现在有了转接头（SunxindaAdapter）在门口帮着拆盒子，
 * 外面的调度员再也不用操心我长什么样了，直接就能拿到最纯粹的运单号文字。
 */
public class DeliveryResult {
    private final String trackingNo;

    public DeliveryResult(String trackingNo) {
        this.trackingNo = trackingNo;
    }

    public String getTrackingNo() {
        return trackingNo;
    }
}
