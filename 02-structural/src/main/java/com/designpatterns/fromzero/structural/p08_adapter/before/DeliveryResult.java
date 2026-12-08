package com.designpatterns.fromzero.structural.p08_adapter.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是顺心达发货后塞回来的“回执小盒子”！
 * 咱自己系统只想要一张写着快递单号的纯文字纸条（String），
 * 可顺心达偏要把纸条装进我这个小盒子里再递回来，还得你自己动手拆盒子拿单号。
 * 因为我是第三方工具包里的成品类，咱没法让顺心达直接改掉这个习惯。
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
