package com.designpatterns.fromzero.behavioral.p23_mediator.after;

/**
 * 【角色自我介绍：收货地址同学（页面控件 1 号）】
 *
 * 他只管记住顾客选了哪个地区的收货地址（比如同城 LOCAL 还是偏远地区 REMOTE）。
 * 顾客一改地址，他绝不私自跑去叫运费同学重算、也不去改总价或按钮，只老老实实举手向班长报告一声！
 */
public class AddressComponent extends PageComponent {

    /** 顾客当前选中的收货地区，一开始还没选，所以是空字符串 ""。 */
    private String region = "";

    /**
     * 顾客重新选了一个收货地区。
     */
    public void selectRegion(String region) {
        // 如果外面传了个 null 就当空字符串，否则顺手把前后多余空格去掉
        this.region = region == null ? "" : region.trim();
        // 只改好自己的状态，然后举手向班长报告“我（地址）变啦”，绝不私自拉扯运费、总价或按钮
        notifyChanged();
    }

    public String getRegion() {
        return region;
    }

    public boolean hasValidAddress() {
        return !region.isEmpty();
    }
}
