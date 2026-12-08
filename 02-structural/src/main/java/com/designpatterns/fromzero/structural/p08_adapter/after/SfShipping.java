package com.designpatterns.fromzero.structural.p08_adapter.after;

/**
 * 【角色自我介绍 · 适配器重构版】嗨，我是老朋友顺丰快递！
 * 因为我本来就实现了咱家的 Shipping 标准插头，所以完全不需要转接头，
 * 新来的顺心达套上转接头以后，和我并排站在一起，调度员看咱俩长得一模一样！
 */
public class SfShipping implements Shipping {
    @Override
    public String ship(String address, double weight) {
        // 照旧生成以 "SF-" 开头的顺丰运单号，直接满足 Shipping 的返回值要求
        return "SF-" + Math.abs(address.hashCode() % 10000) + "-" + Math.round(weight * 10);
    }
}
