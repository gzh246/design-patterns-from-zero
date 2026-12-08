package com.designpatterns.fromzero.behavioral.p24_visitor.after;

/**
 * 【角色自我介绍：“服务商品”小朋友（按小时算钱的上门服务，比如家政保洁）】
 *
 * 在 Before 反例里，最惨的就是他——大家用 instanceof 挨个猜身份时一不小心把他忘了，
 * 害他白干 3 小时算成 0 元！现在换成体检医生上门，他只要亮出自己的名牌，绝不会再被漏掉！
 */
public class ServiceProduct implements Product {

    /** 服务项目的名称（比如“家政保洁”）。 */
    private final String name;
    /** 每小时服务费（比如 80 元/小时）。 */
    private final double hourlyRate;
    /** 一共预约了几个小时（比如 3 小时）。 */
    private final int hours;

    public ServiceProduct(String name, double hourlyRate, int hours) {
        this.name = name;
        this.hourlyRate = hourlyRate;
        this.hours = hours;
    }

    public String getName() {
        return name;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public int getHours() {
        return hours;
    }

    /**
     * 两步精准配对（先按商品类型拐一次，再按操作类型拐一次）：
     * 举起名牌 this 回喊医生，精准落进 visit(ServiceProduct)，再也不会被漏算成 0 元！
     */
    @Override
    public void accept(ProductVisitor visitor) {
        visitor.visit(this);
    }
}
