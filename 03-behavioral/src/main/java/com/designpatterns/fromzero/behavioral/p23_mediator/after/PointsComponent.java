package com.designpatterns.fromzero.behavioral.p23_mediator.after;

/**
 * 【角色自我介绍：奖励积分小管家同学（页面控件 5 号）】
 *
 * 他专门算“买完这单能送顾客多少积分”——规矩很简单：最后实付满 1 块钱就送 1 积分（小数零头舍掉）。
 * 他绝不自己偷偷去偷看旧价格，永远等班长把刚刚算好的最新应付总价递过来，再刷新积分！
 */
public class PointsComponent extends PageComponent {

    /** 顾客下完这一单可以拿到的奖励积分数。 */
    private int earnablePoints;

    /** 听班长指挥：拿着刚刚算出来的最新应付总价，去掉零头刷新可得积分。 */
    public void refresh(double payable) {
        this.earnablePoints = (int) Math.floor(payable);
    }

    public int getEarnablePoints() {
        return earnablePoints;
    }
}
