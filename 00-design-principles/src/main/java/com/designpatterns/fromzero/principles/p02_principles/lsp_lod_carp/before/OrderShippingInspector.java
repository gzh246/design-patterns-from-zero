package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before;

/**
 * 【爱翻别人四层口袋的快递查件员】跨了太多层去掏别人肚子里的东西，管得太宽。
 * 它本来只想问订单一句“这单寄到哪个城市”，却不得不认识 User、Address、City 一大堆陌生人！
 * 只要中间任何一层改了字段名、或者哪一层是空的（null），这行代码当场就会报空指针崩溃！
 */
public class OrderShippingInspector {

    // 查收货城市名：为了拿到城市，被迫写出一长串“火车连环追尾”式的链式调用
    public String resolveCityName(Order order) {
        // 【四层翻口袋爆雷行！】第 1 层翻出用户 -> 第 2 层翻出地址 -> 第 3 层翻出城市 -> 第 4 层才拿到名字！
        // 只要中间有一层返回 null（比如新用户还没填地址），程序立刻抛 NullPointerException 闪退
        return order.getUser().getAddress().getCity().getName();
    }
}
