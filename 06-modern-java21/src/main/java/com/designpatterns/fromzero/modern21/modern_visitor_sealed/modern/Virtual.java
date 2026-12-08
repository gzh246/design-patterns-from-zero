package com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern;

/**
 * 【新写法：虚拟商品数据卡片（Java 16 record）】—— 对比 20 多行的 ClassicVirtual！
 *
 * 同样是“一行顶过去 30 行的小卡片”，只记录商品编号和价格，
 * 既是 Product 铁锁合同批准的 3 位合法成员之一，又干净得连一行多余的模板代码都没有。
 */
public record Virtual(String sku, double price) implements Product {
}
