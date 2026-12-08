package com.designpatterns.fromzero.labs.lab02_four_wrappers.decorator;

import com.designpatterns.fromzero.labs.lab02_four_wrappers.Shipping;

/**
 * 【角色自我介绍】“短信提醒”功能外套（具体装饰器 1）
 *
 * 穿外套的理由：给原来的发货加个新本领——发完货顺手给买家发一条提醒短信！
 * 它不改接口，所以随时可以脱掉，也可以和保价外套随便叠穿。
 */
public class SmsShippingDecorator extends ShippingDecorator {

    public SmsShippingDecorator(Shipping delegate) {
        // 把要套在里面的那一层交给父类保管好
        super(delegate);
    }

    @Override
    public String ship(String orderId, String address, double weightKg) {
        // 第 1 步：先让里面的那一层照常完成发货，拿到原本的回执单
        String base = delegate.ship(orderId, address, weightKg);
        // 第 2 步：在原回执单后面贴上一枚“已发短信通知”的新标签
        return base + "+SMS_NOTIFY";
    }
}
