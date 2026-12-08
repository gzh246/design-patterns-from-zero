package com.designpatterns.fromzero.behavioral.p20_state.after;

/**
 * 【角色自我介绍】我是“已取消终局卡”（具体状态卡之一，游戏结束状态）。
 *
 * 生活比喻：就像闯关游戏里已经按了“退出本局”——订单彻底作废关门啦！
 * 只要换上了我这张终局卡，不管是想补付钱、想发货，还是再点一次取消，
 * 统统挡在门外，绝不允许“死而复生”乱改状态！
 */
public class CancelledState implements OrderState {

    @Override
    public String name() {
        return "CANCELLED";
    }

    @Override
    public void pay(OrderContext order) {
        // 订单已经取消作废，不能再扣顾客的钱
        throw new IllegalStateException("订单已取消，无法支付");
    }

    @Override
    public void ship(OrderContext order) {
        // 订单已经取消作废，更不可能发快递出去
        throw new IllegalStateException("订单已取消，无法发货");
    }

    @Override
    public void cancel(OrderContext order) {
        // 已经取消过一次了，提醒别重复操作
        throw new IllegalStateException("订单已取消，请勿重复操作");
    }
}
