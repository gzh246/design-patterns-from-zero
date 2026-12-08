package com.designpatterns.fromzero.labs.lab02_four_wrappers.decorator;

import com.designpatterns.fromzero.labs.lab02_four_wrappers.Shipping;

/**
 * 【角色自我介绍】最里面的打底秋衣（基础标准发货）
 *
 * 在装饰器“一层层穿外套”的游戏里，它是站在最里层的素颜小人：
 * 什么附加服务都不带，只老老实实把包裹寄出去。
 * 以后想加“短信提醒”或“保价”，往它身上套外套就行了！
 */
public class StandardShipping implements Shipping {

    @Override
    public String ship(String orderId, String address, double weightKg) {
        // 只干最基础的发货，返回一张干干净净的标准回执单
        return "SHIP[" + orderId + "->" + address + "," + weightKg + "kg]";
    }
}
