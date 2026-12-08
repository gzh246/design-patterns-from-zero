package com.designpatterns.fromzero.modern21.modern_strategy_template.boundary;

import java.util.Map;
import java.util.function.Function;

/**
 * 【反面教材（踩坑边界）：千万别把巨型业务硬塞进一条 Lambda 里！】
 *
 * 给 10 岁孩子讲个真实故事：
 * 三五行算术公式用 Lambda 非常爽，就像把一道凉拌黄瓜装进小碟子；
 * 可要是把几十行带风控、查库、温控规则、多步校验的冷链大业务硬塞进一条 Lambda，
 * 就像把整桌满汉全席全都倒进一口锅里搅成一锅粥！
 * 更可怕的是：半夜线上出故障报警，错误堆栈里只能看到黑糊糊的 lambda$new$0 这种没名字的代号，
 * 根本看不出是“订单校验炸了”还是“深冷温控炸了”，也没法把其中一小块单独拎出来做单元测试！
 * 正确做法请看旁边正例 ColdChainShippingStrategy。
 */
public class GiantLambdaIncident {

    // 用 Java 16 record（数据小卡片）记录一张冷链订单的 5 项信息：单号、重量、距离、温度、有没有保温箱
    public record ColdChainOrder(String orderId, double weightKg, double distanceKm,
                                 double temperatureCelsius, boolean insulatedBox) {
    }

    // 警告：下面这个 Map 里藏着一个“巨无霸匿名 Lambda”（吃进 ColdChainOrder，吐出运费 Double）
    private final Map<String, Function<ColdChainOrder, Double>> giantMap = Map.of(
            // 一旦这段匿名代码在半夜抛出异常，JVM 报错位置只会印出类似 lambda$new$0 的神秘代号
            "coldChain", order -> {
                // 第 1 陀代码：检查订单对象和订单号是不是空的
                if (order == null || order.orderId() == null || order.orderId().isBlank()) {
                    throw new IllegalArgumentException("订单号不能为空");
                }
                // 第 2 陀代码：检查重量不能 <= 0、距离不能是负数
                if (order.weightKg() <= 0 || order.distanceKm() < 0) {
                    throw new IllegalArgumentException("重量与距离非法");
                }
                // 第 3 陀代码：算基础冷链车费（重量 × 4.5 + 距离 × 1.2）
                double base = order.weightKg() * 4.5 + order.distanceKm() * 1.2;
                // 第 4 陀代码：算低温附加费——深冷/冷冻/超温全挤在这一坨 if-else 里，乱成一锅粥
                double tempSurcharge = 0.0;
                if (order.temperatureCelsius() < -18.0) {
                    // 零下 18 度以下属于“深冷运输”，没配保温箱直接报警炸锅！（堆栈里只会显示 lambda$...）
                    if (!order.insulatedBox()) {
                        throw new IllegalStateException("深冷运输必须配备保温箱");
                    }
                    tempSurcharge = 25.0;
                } else if (order.temperatureCelsius() < 0.0) {
                    // 零下 18 度到 0 度之间属于普通冷冻，加收 12 元制冷费
                    tempSurcharge = 12.0;
                } else if (order.temperatureCelsius() > 15.0) {
                    // 超过 15 度连冷链标准都达不到，直接拒绝接单
                    throw new IllegalArgumentException("冷链温度超标: " + order.temperatureCelsius());
                }
                // 第 5 陀代码：如果配了保温箱，再加 8 元箱子费，最后全部加在一起返回
                double packagingFee = order.insulatedBox() ? 8.0 : 0.0;
                return base + tempSurcharge + packagingFee;
            }
    );

    public double process(String type, ColdChainOrder order) {
        // 按类型查表取出巨型 Lambda 小机器
        Function<ColdChainOrder, Double> fn = giantMap.get(type);
        // 查不到这个类型就报错
        if (fn == null) {
            throw new IllegalArgumentException("Unknown type: " + type);
        }
        // 启动巨型 Lambda 执行计算（一旦里面抛异常，堆栈帧里全是难懂的 lambda$...）
        return fn.apply(order);
    }
}
