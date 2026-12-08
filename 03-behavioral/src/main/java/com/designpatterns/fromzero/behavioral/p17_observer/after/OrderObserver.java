package com.designpatterns.fromzero.behavioral.p17_observer.after;

/**
 * 【角色自我介绍】我是“校园大喇叭听众证”（观察者接口）。
 *
 * 生活比喻：不管你是管仓库的、发短信的、算积分的，还是明天临时来发返佣奖品的，
 * 只要领了这张听众证（实现这个接口），大喇叭就能把广播消息递到你耳朵里！
 * 订单和大喇叭只认这张统一听众证，压根不用认识台下具体站着哪几位。
 */
public interface OrderObserver {

    /** 当校园大喇叭喊出“有订单付款成功啦！”时，每个听众收到小纸条后要做的反应。 */
    void onPaySuccess(OrderPaidEvent event);
}
