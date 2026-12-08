package com.designpatterns.fromzero.structural.p08_adapter.after;

import java.util.Objects;

/**
 * 【角色自我介绍 · 适配器重构版】嗨，我还是那个订单发货调度员，但我现在幸福多了！
 * 有了“电源转接头”（SunxindaAdapter）后，我根本不用知道顺心达长什么样，也不用写乱七八糟的 instanceof。
 * 以后老板再签十家奇葩接口的新快递公司，我这里一行代码都不用改，配个新转接头就能直接上岗！
 */
public class OrderDispatchService {

    public String dispatch(Shipping shipping, String address, double weight) {
        // 先确认真的递过来一位快递员（防止传 null 导致后面莫名其妙空指针崩溃）
        Objects.requireNonNull(shipping, "shipping must not be null");
        // 我只管说咱家统一普通话 ship(地址, 重量)；背后如果是顺心达，转接头会默默替我翻译好
        return shipping.ship(address, weight);
    }
}
