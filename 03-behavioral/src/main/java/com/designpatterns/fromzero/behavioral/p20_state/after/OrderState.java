package com.designpatterns.fromzero.behavioral.p20_state.after;

/**
 * 【角色自我介绍】我是“红绿灯 / 闯关游戏状态卡”的统一卡片模子（状态接口）。
 *
 * 生活比喻：以前用文字记状态既容易写错字又容易漏规矩；现在我们把每个状态做成一张
 * 有规矩的专属卡片（未支付卡、已支付卡、已发货卡、已取消卡）！
 * 每张卡片上都清楚印着：亮着我这张卡时，按“付款”“发货”“取消”三个按钮，
 * 到底是大喊“门都没有！”拦停，还是批准换成下一张闯关卡！
 */
public interface OrderState {

    /** 报出这张状态卡的正式名称（例如 "UNPAID"、"PAID"）。 */
    String name();

    /** 亮着当前状态卡时，有人按下“付款”按钮怎么处理。 */
    void pay(OrderContext order);

    /** 亮着当前状态卡时，有人按下“发货”按钮怎么处理。 */
    void ship(OrderContext order);

    /** 亮着当前状态卡时，有人按下“取消订单”按钮怎么处理。 */
    void cancel(OrderContext order);
}
