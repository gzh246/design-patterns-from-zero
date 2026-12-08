package com.designpatterns.fromzero.behavioral.p23_mediator.after;

/**
 * 【角色自我介绍：应付总价计算器同学（页面控件 4 号）】
 *
 * 他手里攥着商品本身的价格（goodsAmount），每当班长把最新的“运费”和“优惠券减免额”递给他时，
 * 他就按小公式「商品原价 + 运费 - 优惠券」算出顾客最后真正要付多少钱（最少是 0 元，不会倒贴钱）。
 */
public class PriceComponent extends PageComponent {

    /** 购物车里商品原本的总价（定下来就不变了）。 */
    private final double goodsAmount;
    /** 加上运费、扣掉优惠券后，顾客最终要付的钱。 */
    private double payable;

    public PriceComponent(double goodsAmount) {
        this.goodsAmount = goodsAmount;
        this.payable = goodsAmount;
    }

    /** 听班长指挥：用最新运费和优惠券重算应付总价（最低 0 元，不能倒贴）。 */
    public void recalculate(double shippingFee, double couponDiscount) {
        this.payable = Math.max(0.0, goodsAmount + shippingFee - couponDiscount);
    }

    public double getGoodsAmount() {
        return goodsAmount;
    }

    public double getPayable() {
        return payable;
    }
}
