package com.designpatterns.fromzero.behavioral.p23_mediator.after;

/**
 * 【角色自我介绍：“提交订单”大按钮同学（页面控件 6 号）】
 *
 * 他就像游乐园门口的检票闸机，只负责亮绿灯（enabled = true，可以点）或亮红灯（false，灰掉不让点）。
 * 什么时候才能亮绿灯？只有等班长把前面运费、总价全算妥当了，而且确认“地址填好了 + 总价正常”，才让他亮灯！
 */
public class SubmitButtonComponent extends PageComponent {

    /** 按钮当前是不是亮着可点击的状态（true = 可以点，false = 灰掉禁用）。 */
    private boolean enabled;

    /**
     * 听班长指挥：根据“有没有填收货地址”和“最终应付金额”，决定按钮亮不亮。
     */
    public void updateState(boolean hasValidAddress, double payable) {
        // 必须同时满足两个条件才能下单：1) 已经选好有效收货地址；2) 应付总价不是奇怪的负数
        this.enabled = hasValidAddress && payable >= 0.0;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
