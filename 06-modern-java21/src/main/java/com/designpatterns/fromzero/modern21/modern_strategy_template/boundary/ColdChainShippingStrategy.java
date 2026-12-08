package com.designpatterns.fromzero.modern21.modern_strategy_template.boundary;

/**
 * 【正面教材（退回独立类）：复杂策略就该老老实实写独立具名类！】
 *
 * 给 10 岁孩子打个比方：
 * 和旁边那锅乱炖的 GiantLambdaIncident 对比一下——
 * 当业务超过十几行、带着多步校验、温控风控规则，或者以后还要查数据库/调接口时，
 * 千万别死磕 Lambda，老老实实盖一间有正经门牌号的房子（独立策略类），把菜一道一道摆在干净的盘子里！
 * 最大好处：半夜线上报警时，错误日志直接指着鼻子告诉你：
 * “是在 ColdChainShippingStrategy 里的 applyTemperatureSurcharge 温控步骤炸了！”
 * 一秒钟定位现场，再也不用对着黑糊糊的 lambda$... 抓瞎！
 */
public class ColdChainShippingStrategy {

    // 总控入口像一份清晰的“食谱目录”，一眼就能看懂冷链运费分哪 4 步算完
    public double calculate(GiantLambdaIncident.ColdChainOrder order) {
        // 第 1 步：先请专门的“安检员方法”检查订单基本信息（若未来要注入风控/查库组件，也可通过构造器优雅注入）
        validateOrder(order);
        // 第 2 步：算出基础冷链里程与称重费
        double baseFee = order.weightKg() * 4.5 + order.distanceKm() * 1.2;
        // 第 3 步：请专门的“温控核算方法”算低温附加费——出错时堆栈会精准报出这个方法名！
        double tempSurcharge = applyTemperatureSurcharge(order);
        // 第 4 步：看有没有选配保温箱（有就加 8 元，没有加 0 元），最后求和返回
        double packagingFee = order.insulatedBox() ? 8.0 : 0.0;
        return baseFee + tempSurcharge + packagingFee;
    }

    // 独立小方法 1：专门负责基本资料安检，逻辑清爽、名字自带说明书
    private void validateOrder(GiantLambdaIncident.ColdChainOrder order) {
        // 检查订单卡片是不是空的，订单号有没有填
        if (order == null || order.orderId() == null || order.orderId().isBlank()) {
            throw new IllegalArgumentException("订单号不能为空");
        }
        // 检查重量和距离是不是合理数字
        if (order.weightKg() <= 0 || order.distanceKm() < 0) {
            throw new IllegalArgumentException("重量与距离非法");
        }
    }

    // 独立小方法 2：专门负责温控分级与深冷保温箱检查（异常堆栈里的清晰坐标！）
    private double applyTemperatureSurcharge(GiantLambdaIncident.ColdChainOrder order) {
        // 档位 A：低于 -18°C 的超低温深冷运输，没配保温箱直接报警，配了加收 25 元
        if (order.temperatureCelsius() < -18.0) {
            if (!order.insulatedBox()) {
                throw new IllegalStateException("深冷运输必须配备保温箱");
            }
            return 25.0;
        }
        // 档位 B：-18°C 到 0°C 之间的普通冷冻，加收 12 元制冷费
        if (order.temperatureCelsius() < 0.0) {
            return 12.0;
        }
        // 档位 C：高于 15°C 根本不算冷链了，温度超标直接拒绝
        if (order.temperatureCelsius() > 15.0) {
            throw new IllegalArgumentException("冷链温度超标: " + order.temperatureCelsius());
        }
        // 档位 D：0°C ~ 15°C 的常规冷藏，不收额外温控费
        return 0.0;
    }
}
