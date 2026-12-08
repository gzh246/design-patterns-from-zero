package com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern;

/**
 * 【新写法：上门服务数据卡片（Java 16 record）】—— 对比 30 行的 ClassicService！
 *
 * 一行写完服务编号、每小时收费和预约工时，
 * 既自带只读字段、构造器和比较相等，又是 Product 密封大家庭里最后一位合法成员。
 */
public record Service(String sku, double hourlyRate, int hours) implements Product {
}
