package com.designpatterns.fromzero.structural.p08_adapter.after;

/**
 * 【角色自我介绍 · 适配器重构版】嗨，我依然是顺心达快递自带的“发货申请表”！
 * 注意看：重构后我一行代码都没被改过（因为现实里外部 jar 包压根改不动）。
 * 区别在于：以前要让业务代码自己来填我这张麻烦表，现在有“电源转接头”（SunxindaAdapter）替大家包办了！
 */
public class DeliveryRequest {
    private String receiverAddress;
    private double parcelWeight;

    public String getReceiverAddress() {
        return receiverAddress;
    }

    public void setReceiverAddress(String receiverAddress) {
        this.receiverAddress = receiverAddress;
    }

    public double getParcelWeight() {
        return parcelWeight;
    }

    public void setParcelWeight(double parcelWeight) {
        this.parcelWeight = parcelWeight;
    }
}
