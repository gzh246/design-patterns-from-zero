package com.designpatterns.fromzero.behavioral.p17_observer.after;

import java.util.List;

/**
 * 【角色自我介绍】我是听广播的“仓库库存管理员”（具体观察者之一）。
 *
 * 生活比喻：我平时专心守在仓库里，只要校园大喇叭喊一声“有订单付款成功啦！”，
 * 我一听见就立刻跑去把对应的商品库存扣掉，不需要订单亲自跑来敲我的门！
 */
public class InventoryObserver implements OrderObserver {

    private final List<String> trace;

    public InventoryObserver(List<String> trace) {
        this.trace = trace;
    }

    @Override
    public void onPaySuccess(OrderPaidEvent event) {
        // 听到大喇叭广播后，立刻从喜报纸条上读出订单号，登记“已扣减库存”
        trace.add("INVENTORY_DEDUCTED:" + event.orderId());
    }
}
