package com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic;

/**
 * 【老写法：传统上门服务类（比如装空调、修电脑）】—— 对比旁边 1 行搞定的 modern.Service！
 *
 * 上门服务按“每小时多少钱 × 干了几小时”算账。
 * 在老写法里，不仅要手写 3 个字段、构造器和 getter，还得背上 accept 传球代码；
 * 等你看完旁边 Java 21 的 record Service，一定会感叹“原来 1 行就能写完”！
 */
public class ClassicService implements ClassicProduct {
    // 上门服务的 3 条只读信息：服务编号、每小时单价、预约工时（小时）
    private final String sku;
    private final double hourlyRate;
    private final int hours;

    // 手写构造器：把服务编号、时薪和工时锁进只读字段
    public ClassicService(String sku, double hourlyRate, int hours) {
        this.sku = sku;
        this.hourlyRate = hourlyRate;
        this.hours = hours;
    }

    public String getSku() {
        return sku;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public int getHours() {
        return hours;
    }

    @Override
    public <R> R accept(ClassicProductVisitor<R> visitor) {
        // 接力传球第 2 跳：大喊“我是上门服务！”，把自己交到访问者的 visitService 窗口里算账
        return visitor.visitService(this);
    }
}
