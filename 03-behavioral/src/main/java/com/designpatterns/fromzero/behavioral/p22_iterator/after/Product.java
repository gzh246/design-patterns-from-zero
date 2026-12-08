package com.designpatterns.fromzero.behavioral.p22_iterator.after;

/**
 * 【角色自我介绍：商品信息小卡片】
 * 货架上每件商品的小标签，写着商品编号（比如 ARR-0）、商品名称、有没有货在卖和售价，印好后不能涂改。
 */
public record Product(String sku, String name, boolean inStock, double price) {
}
