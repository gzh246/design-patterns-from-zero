package com.designpatterns.fromzero.behavioral.p23_mediator.after;

/**
 * 【角色自我介绍：全班的“班长 / 机场塔台调度员”接口（中介者模式核心）】
 *
 * 想象下单页面上有 6 个同学（优惠券、地址、运费、总价、积分、提交按钮）。
 * 以前他们谁变了就私下去拉扯别的同学，拉成一团乱麻似的蜘蛛网。
 * 现在全班立了唯一一条铁规矩：同学之间不许私下对话！谁有变化，一律只举手向“班长”报告：
 * mediator.changed(this)（“报告班长，我变啦！”）。
 */
public interface Mediator {

    /**
     * 班长接收报告的唯一电话热线。
     *
     * @param source 到底是哪个同学打来的报告电话（比如地址同学或优惠券同学把自己 this 报上来）
     */
    void changed(PageComponent source);
}
