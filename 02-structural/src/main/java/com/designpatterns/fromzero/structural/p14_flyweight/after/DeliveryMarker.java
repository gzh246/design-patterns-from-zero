package com.designpatterns.fromzero.structural.p14_flyweight.after;

import java.util.Objects;

/**
 * 【角色自我介绍 · 享元重构版】嗨，我是瘦身成功的“超轻量订单小标签”！
 * 我身上只背两样轻飘飘的东西：自己独有的经纬度坐标，和指向公共储物柜共享图标（MarkerIcon）的引用，绝不自己复印 4KB 图片！
 * 10,000 个订单加起来，内存瘦得像羽毛一样轻！
 */
public record DeliveryMarker(double lat, double lng, MarkerIcon icon) {
    public DeliveryMarker {
        Objects.requireNonNull(icon, "icon must not be null");
    }

    // 画到地图上：把自己的私人坐标临时递给公共图标去画
    public String render() {
        return icon.draw(lat, lng);
    }
}
