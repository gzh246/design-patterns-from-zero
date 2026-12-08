package com.designpatterns.fromzero.behavioral.p17_observer.after;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 【角色自我介绍】我是“校园大喇叭广播站”（事件总线 / 主题）。
 *
 * 生活比喻：订单只管对着我这个大喇叭喊一声“我付款成功啦！”，
 * 我负责保管一张听众名单，然后把喜报挨个念给每一位来订阅的听众听。
 * 我压根不需要认识台下站的是库存阿姨还是短信哥哥——谁想听就来登记（subscribe），
 * 不想听了随时走人（unsubscribe），订单代码一行都不用动！
 */
public class OrderEventBus {

    // 【辅助代码，先不用细看】听众名单（广播时就算有人临时加入或离开，也不会冲突报错）
    private final List<OrderObserver> observers = new CopyOnWriteArrayList<>();

    /** 报名听广播：新来的同学（比如返佣、打标）来登记一下就行，绝不用改订单代码。 */
    public void subscribe(OrderObserver observer) {
        // 先检查别把“空气（null）”登记进名单里
        Objects.requireNonNull(observer, "observer must not be null");
        // 同一个听众别重复登记两遍，免得同样的话听两次、积分加两遍！
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /** 取消听广播：活动结束了就从名单里划掉名字，别人照样听广播，互不影响。 */
    public boolean unsubscribe(OrderObserver observer) {
        return observers.remove(observer);
    }

    /** 拉响校园大喇叭：把“付款成功”的喜报小纸条，挨个通知名单上的每一位听众。 */
    public void publishPaySuccess(OrderPaidEvent event) {
        Objects.requireNonNull(event, "event must not be null");
        // 真实大项目里的“避坑小贴士”：
        // 这里为了教学好懂，是一个接一个当场喊完；在真正的线上商城里，
        // 如果某个不太紧急的听众（比如发短信、记日志）突然摔一跤报错或动作太慢，
        // 会把后面排队的听众也卡住——实战中通常要用 try-catch 把每个听众隔开保护，或者丢给后台消息队列慢慢处理。
        for (OrderObserver observer : observers) {
            observer.onPaySuccess(event);
        }
    }

    public int subscriberCount() {
        return observers.size();
    }
}
