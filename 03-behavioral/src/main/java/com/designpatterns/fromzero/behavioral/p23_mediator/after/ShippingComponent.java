package com.designpatterns.fromzero.behavioral.p23_mediator.after;

/**
 * 【角色自我介绍：运费小算盘同学（页面控件 3 号）】
 *
 * 他专门负责根据顾客的收货地区，算出一共要收多少快递费：
 * 同城（LOCAL）收 5 元，偏远地区（REMOTE）收 25 元，其他普通地区收 10 元。
 * 他完全不认识地址同学，只等班长把最新地区递过来叫他重算！
 */
public class ShippingComponent extends PageComponent {

    /** 当前算出来的快递费，默认按普通地区 10 元起步。 */
    private double shippingFee = 10.0;

    /**
     * 听班长指挥：拿着最新收货地区，重新算一遍快递费。
     */
    public void recalculate(String region) {
        // 偏远地区收 25 元，同城收 5 元，其他地区按标准 10 元算
        if ("REMOTE".equalsIgnoreCase(region)) {
            this.shippingFee = 25.0;
        } else if ("LOCAL".equalsIgnoreCase(region)) {
            this.shippingFee = 5.0;
        } else {
            this.shippingFee = 10.0;
        }
    }

    public double getShippingFee() {
        return shippingFee;
    }
}
