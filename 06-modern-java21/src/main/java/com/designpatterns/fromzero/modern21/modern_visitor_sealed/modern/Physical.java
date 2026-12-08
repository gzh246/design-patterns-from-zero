package com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern;

/**
 * 【新写法：实体商品数据卡片（Java 16 record）】—— 请回头对比 30 多行的 ClassicPhysical！
 *
 * 一行顶过去 30 行的小卡片：自动配齐只读字段（商品编号、价格、重量）、构造器、
 * 读数据方法和比较相等，再也不用背沉重的 accept(visitor) 传球代码！
 * 另外 record 天生自带“不可再被继承（final）”属性，刚好符合 Product 铁锁合同的要求。
 */
public record Physical(String sku, double price, double weightKg) implements Product {
}
