package com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic;

/**
 * 【老写法：传统“算总价”访问者】—— 对比 Java 21 ProductOperations.calcPrice 里的几行 switch！
 *
 * 给 10 岁孩子打个比方：
 * 这是一位专门管算钱的“收银员小哥”，为了让他分别给 3 种商品算账，我们专门为他建了这整个类文件，
 * 并在里面开了 3 个 visitXxx 窗口等商品自己找上门。
 */
public class ClassicPriceVisitor implements ClassicProductVisitor<Double> {
    @Override
    public Double visitPhysical(ClassicPhysical physical) {
        // 实体商品总价 = 商品标价 + 重量 × 2 元（打包耗材与基础处理费）
        return physical.getPrice() + physical.getWeightKg() * 2.0;
    }

    @Override
    public Double visitVirtual(ClassicVirtual virtual) {
        // 虚拟商品不用打包也不用发快递，标价多少钱就收多少钱
        return virtual.getPrice();
    }

    @Override
    public Double visitService(ClassicService service) {
        // 上门服务总价 = 每小时单价 × 服务小时数
        return service.getHourlyRate() * service.getHours();
    }
}
