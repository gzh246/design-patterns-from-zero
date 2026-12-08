package com.designpatterns.fromzero.behavioral.p20_state.after;

/**
 * 【角色自我介绍】我是“已发货状态卡”（具体状态卡之一）。
 *
 * 生活比喻：快递小哥已经把包裹装上货车开跑啦！
 * 所以亮着我这张卡时，规矩铁面无私：不能再付钱、不能再发一次货、也不能直接点取消，
 * 这三个按钮统统拦住说“不行”！
 */
public class ShippedState implements OrderState {

    @Override
    public String name() {
        return "SHIPPED";
    }

    @Override
    public void pay(OrderContext order) {
        // 货都已经在路上了，早付过钱了，不用再支付
        throw new IllegalStateException("订单已发货，无需支付");
    }

    @Override
    public void ship(OrderContext order) {
        // 包裹已经发出一份了，拦住防止仓库糊涂再发第二份！
        throw new IllegalStateException("订单已发货，请勿重复发货");
    }

    @Override
    public void cancel(OrderContext order) {
        // 快递车已经开走了，不能一键直接取消，直接拦停提示
        throw new IllegalStateException("订单已发货，不能直接取消");
    }
}
