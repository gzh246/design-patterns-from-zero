package com.designpatterns.fromzero.behavioral.p24_visitor.after;

/**
 * 【角色自我介绍：第 1 位上门体检医生 —— “算价医生”（具体访问者）】
 *
 * 这位医生提着小算盘进教室，专门负责把购物车里各种商品的钱加起来。
 * 他自带三页专属体检表，分别照顾实物、虚拟、服务三种小朋友。
 *
 * 最爽的好处：以后业务又想要“算积分医生”“财务对账医生”，
 * 只需再新请一位医生（新建一个 ProductVisitor 类），教室里那三个商品小朋友一行代码都不用动！
 */
public class PriceVisitor implements ProductVisitor {

    /** 医生手里的记账本：一路走一路把检查到的商品价格累加进来。 */
    private double totalPrice = 0.0;

    /**
     * 体检本第 1 页（查实物商品）：直接把商品的单价记到总价里。
     */
    @Override
    public void visit(PhysicalProduct product) {
        totalPrice += product.getUnitPrice();
    }

    /**
     * 体检本第 2 页（查虚拟商品）：按「面值 × 折扣率」算折后价再累加。
     */
    @Override
    public void visit(VirtualProduct product) {
        totalPrice += product.getFaceValue() * product.getDiscountRate();
    }

    /**
     * 体检本第 3 页（查服务商品）：按「每小时单价 × 小时数」算服务费再累加。
     */
    @Override
    public void visit(ServiceProduct product) {
        totalPrice += product.getHourlyRate() * product.getHours();
    }

    public double getTotalPrice() {
        return totalPrice;
    }
}
