package com.designpatterns.fromzero.labs.lab02_four_wrappers.decorator;

import com.designpatterns.fromzero.labs.lab02_four_wrappers.Shipping;

/**
 * 【角色自我介绍】“包裹保价”功能外套（具体装饰器 2）
 *
 * 穿外套的理由：再给发货叠一层新本领——万一包裹寄丢了能赔钱！
 * 因为进出都是 Shipping，你想先穿短信外套再穿保价外套，或者先穿保价再穿短信，怎么叠都行。
 */
public class InsuranceShippingDecorator extends ShippingDecorator {

    public InsuranceShippingDecorator(Shipping delegate) {
        // 把要套在里面的那一层交给父类保管好
        super(delegate);
    }

    @Override
    public String ship(String orderId, String address, double weightKg) {
        // 第 1 步：先让里面的那一层照常把货发出去，拿到原本的回执单
        String base = delegate.ship(orderId, address, weightKg);
        // 第 2 步：在原回执单后面再贴上一枚“已买保价”的新标签
        return base + "+INSURED";
    }
}
