package com.designpatterns.fromzero.labs.lab02_four_wrappers.decorator;

import com.designpatterns.fromzero.labs.lab02_four_wrappers.Shipping;

import java.util.Objects;

/**
 * 【角色自我介绍】“万能外套”的公共模板（装饰器抽象基类 Decorator）
 *
 * 四个“穿外套”模式之一——它穿外套的理由是“一层层加厚加功能”！
 * 秘密藏在它的两面身份里：
 * - 外面看，它自己就是 Shipping；
 * - 里面呢，它又套着另一个 Shipping（可以是打底秋衣，也可以是另一件外套）；
 * 所以你能像穿衣叠叠乐一样，先套“短信外套”再套“保价外套”，甚至反过来穿也完全没问题！
 */
public abstract class ShippingDecorator implements Shipping {

    // 衣服里面裹着的那一层（可能是基础发货，也可能是另一件外套，甚至是被翻译好的第三方快递）
    protected final Shipping delegate;

    protected ShippingDecorator(Shipping delegate) {
        // 造外套时必须告诉我“这件外套要套在谁身上”，不能套在空气上
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }
}
