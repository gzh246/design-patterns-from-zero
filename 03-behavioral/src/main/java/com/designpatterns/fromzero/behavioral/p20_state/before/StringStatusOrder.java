package com.designpatterns.fromzero.behavioral.p20_state.before;

/**
 * 【角色自我介绍】我是改造前“贴手写文字标签的糊涂订单”（反面教材）。
 *
 * 生活比喻：不用“闯关状态卡 / 红绿灯”，而是拿一根笔在订单上随便手写文字记状态，
 * 结果一下子惹出两个真实的坑：
 * 1. 文字容易写错字：把 "已支付" 手抖写成 "己支付"（“己”和“已”只差一点点），电脑完全不报错，可后面比对时根本认不出来！
 * 2. 规矩散落四处：每个方法里都写一堆 if-else，改代码时一漏写，连“待支付”的订单都能直接放行发货！
 */
public class StringStatusOrder {

    // 危险隐患：用一段随手打的文字表示状态，拼错一个字编译器也不会提醒你
    private String state = "待支付";

    public String getState() {
        return state;
    }

    /** 付款方法：展示“手抖写错别字”的惨案。 */
    public void pay() {
        if ("待支付".equals(state)) {
            // 事故 1：手抖把 "已支付" 敲成了 "己支付"，程序照样运行不报错，埋下大雷！
            this.state = "己支付";
        } else {
            throw new IllegalStateException("当前状态不能支付: " + state);
        }
    }

    /** 发货方法：展示“分支太多漏写拦截”的惨案。 */
    public void ship() {
        if ("退款中".equals(state) || "已取消".equals(state)) {
            throw new IllegalStateException("当前状态不能发货: " + state);
        }
        // 事故 2：新增“退款中”分支时忘了挡住 "待支付"，结果一分钱没付的订单竟然直接发了货！
        this.state = "已发货";
    }

    /** 按标准名字检查是不是 "已支付"——遇到上面写错的 "己支付" 就会返回 false！ */
    public boolean isStandardPaid() {
        return "已支付".equals(state);
    }
}
