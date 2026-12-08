package com.designpatterns.fromzero.behavioral.p24_visitor.after;

/**
 * 【角色自我介绍：第 2 位上门体检医生 —— “算运费医生”（具体访问者）】
 *
 * 这位医生专门提着小秤进教室算快递费：
 * 只有摸得着的“实物商品”需要称重寄快递（每公斤 5 元）；
 * “虚拟商品”直接发电子码，“服务商品”是阿姨自己走上门，所以这两类运费都是 0 元！
 * 把算运费逻辑全收在这一位医生手里，既不弄脏商品类，也不会漏掉任何一种商品。
 */
public class ShippingVisitor implements ProductVisitor {

    /** 医生手里的运费记账本，一路累加需要寄快递的运费。 */
    private double totalShipping = 0.0;

    /**
     * 体检本第 1 页（查实物商品）：按重量称重收费，每公斤 5 元。
     */
    @Override
    public void visit(PhysicalProduct product) {
        totalShipping += product.getWeightKg() * 5.0;
    }

    /**
     * 体检本第 2 页（查虚拟商品）：发短信就能到账，不需要快递小哥，运费加 0 元。
     */
    @Override
    public void visit(VirtualProduct product) {
        totalShipping += 0.0;
    }

    /**
     * 体检本第 3 页（查服务商品）：上门服务不用寄包裹，运费同样加 0 元。
     */
    @Override
    public void visit(ServiceProduct product) {
        totalShipping += 0.0;
    }

    public double getTotalShipping() {
        return totalShipping;
    }
}
