package com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic;

/**
 * 【老写法：传统“算运费”访问者】—— 对比 Java 21 ProductOperations.calcShipping！
 *
 * 每多想出一种新账目（比如算完总价又想算运费），老写法就必须再单独建一个这样的 Visitor 类文件；
 * 而在 Java 21 里，只需要在 ProductOperations 里随手多加一个 5 行的静态方法就行啦！
 */
public class ClassicShippingVisitor implements ClassicProductVisitor<Double> {
    @Override
    public Double visitPhysical(ClassicPhysical physical) {
        // 实体商品要寄快递：每公斤 3 元，但快递员跑一趟最低收 8 元起步价（Math.max 取两者较大的那个）
        return Math.max(8.0, physical.getWeightKg() * 3.0);
    }

    @Override
    public Double visitVirtual(ClassicVirtual virtual) {
        // 虚拟商品通过网线一秒发到账号里，运费当然是 0 元
        return 0.0;
    }

    @Override
    public Double visitService(ClassicService service) {
        // 上门服务不是发快递包裹，运费也是 0 元
        return 0.0;
    }
}
