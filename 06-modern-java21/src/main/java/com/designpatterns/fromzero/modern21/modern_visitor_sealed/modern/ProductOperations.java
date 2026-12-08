package com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern;

/**
 * 【新写法：Java 21 switch 按类型分派 + 顺手掏出 record 字段】（直接淘汰 ClassicPriceVisitor 和 ClassicShippingVisitor！）
 *
 * 给 10 岁孩子的大白话拆解两大“超能力”：
 * 1. 一眼拆盒 + 顺手把里面的字段直接掏出来用：
 *       case Physical(var sku, var price, var weightKg) 的意思是——
 *       直接把商品拆开看它是不是实体商品，如果是，顺手就把里面的编号、单价和重量掏出来变成现成变量拿去算，连 getPrice() 都省啦！
 * 2. 不用写 default 兜底（编译器防漏报警器）：
 *       因为 Product 门口挂了 sealed 铁锁（只有 3 种商品），只要把这 3 个 case 写齐，编译器就放行；
 *       以后新加一种类型时漏改这里，编译器直接报错提醒，比人肉检查靠谱一万倍！
 *       （千万别手痒补一句 default -> 0.0，那等于把烟雾报警器的电池抠掉了！）
 */
public final class ProductOperations {

    // 工具类构造器私有化：里面全是静态工具方法，直接类名点出来用，不让别人白白 new 对象
    private ProductOperations() {
    }

    // 操作 1：算总价（替代整整一个 ClassicPriceVisitor 类！）
    public static double calcPrice(Product product) {
        // 故意不写 default 兜底：拆开商品卡片，按实际类型直接算出总价并返回
        return switch (product) {
            // 如果是实体商品：顺手掏出 price 和 weightKg，按“标价 + 重量 × 2 元”算账
            case Physical(var sku, var price, var weightKg) -> price + weightKg * 2.0;
            // 如果是虚拟商品：顺手掏出 price，标价多少就收多少
            case Virtual(var sku, var price) -> price;
            // 如果是上门服务：顺手掏出时薪 hourlyRate 和小时数 hours，两数相乘
            case Service(var sku, var hourlyRate, var hours) -> hourlyRate * hours;
        };
    }

    // 操作 2：算运费（替代整整一个 ClassicShippingVisitor 类！）
    public static double calcShipping(Product product) {
        // 灵活技巧：需要用内部字段时就顺手把里面的字段直接掏出来用（Physical），不需要读字段时只认类型（Virtual v / Service s）就够了
        return switch (product) {
            // 实体商品掏出重量：每公斤 3 元，但最低起步价 8 元
            case Physical(var sku, var price, var weightKg) -> Math.max(8.0, weightKg * 3.0);
            // 虚拟商品不用寄包裹，直接 0 元运费
            case Virtual v -> 0.0;
            // 上门服务也不用寄包裹，直接 0 元运费
            case Service s -> 0.0;
        };
    }

    // 操作 3：打印结算小票明细——展示“新增一种算账动作”有多轻松：
    // 只要在这儿顺手多写一个静态方法，既不用改 3 个商品 record，也不用新建第三个 Visitor 类！
    public static String formatSettlementLine(Product product) {
        return switch (product) {
            // 实体商品小票：把掏出来的编号、单价、重量拼成一行清晰文字
            case Physical(var sku, var price, var weightKg) ->
                    "PHYSICAL[" + sku + ",price=" + price + ",weight=" + weightKg + "kg]";
            // 虚拟商品小票：标注即时到账价格
            case Virtual(var sku, var price) ->
                    "VIRTUAL[" + sku + ",instantPrice=" + price + "]";
            // 上门服务小票：把时薪和工时拼成 “rate x hours” 的形式
            case Service(var sku, var hourlyRate, var hours) ->
                    "SERVICE[" + sku + ",rate=" + hourlyRate + "x" + hours + "h]";
        };
    }
}
