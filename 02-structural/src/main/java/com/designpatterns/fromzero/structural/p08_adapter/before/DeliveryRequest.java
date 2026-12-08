package com.designpatterns.fromzero.structural.p08_adapter.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是顺心达快递公司自带的“发货申请表”！
 * 你可以把我当成出国旅游时，国外墙上那套“外国规格的电源插座”里的配件——
 * 我是别人家打包好的快递工具包（第三方 jar 包）里的类，咱自己改不了我长什么样。
 * 咱公司发货习惯直接喊“地址、重量”，但我偏偏要求你先把地址和重量填进这张表格里。
 */
public class DeliveryRequest {
    // 顺心达的字段叫 receiverAddress / parcelWeight，跟咱家习惯叫 address / weight 不一样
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
