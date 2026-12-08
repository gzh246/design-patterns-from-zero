package com.designpatterns.fromzero.structural.p08_adapter.after;

/**
 * 【角色自我介绍 · 适配器重构版】嗨，我是咱公司统一规定的“标准插头规范”！
 * 不管外部快递公司的插座长什么样，咱自己的调度服务永远只认我这个标准；
 * 对不上的，一律在中间套一个“电源转接头”解决！
 */
public interface Shipping {
    // 咱家唯一的标准发货口令：传地址和重量，立刻返回一串快递单号
    String ship(String address, double weight);
}
