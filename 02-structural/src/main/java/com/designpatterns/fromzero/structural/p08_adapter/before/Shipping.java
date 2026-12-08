package com.designpatterns.fromzero.structural.p08_adapter.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是咱公司自己定好的“统一快递插座标准”！
 * 就像家里所有电器都约定用“中国标准两脚插头”一样，
 * 咱家商城规定：只要是想接进来的快递公司，都必须听懂 ship(地址, 重量) 这句口令，
 * 并且干完活直接把快递单号（一串文字）交回来。
 */
public interface Shipping {
    // 统一发货口令：给我“收货地址”和“重量”，你直接把快递单号还给我
    String ship(String address, double weight);
}
