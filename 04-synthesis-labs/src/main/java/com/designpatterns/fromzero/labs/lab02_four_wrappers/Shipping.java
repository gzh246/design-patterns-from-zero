package com.designpatterns.fromzero.labs.lab02_four_wrappers;

/**
 * 【角色自我介绍】发货服务的“统一插座标准”（核心接口）
 *
 * 这一整个实验室讲的是四个长得很像的“穿外套（包一层）”模式，它们都围着这个接口转：
 * - 适配器 = 转接头翻译（把插不上的外国插头转成我们的标准插座）；
 * - 装饰器 = 一层层穿外套加功能（外面套一层短信、再套一层保价）；
 * - 代理 = 门口查证件的门卫（插头不变，但没通行证直接拦在门外）；
 * - 门面 = 一键搞定的大按钮（把库存、仓库、发货三摊杂活收成一个按钮）。
 */
public interface Shipping {

    // 统一发货动作：告诉我订单号、收货地址、多少公斤，我就把货发出去并返回回执单
    String ship(String orderId, String address, double weightKg);
}
