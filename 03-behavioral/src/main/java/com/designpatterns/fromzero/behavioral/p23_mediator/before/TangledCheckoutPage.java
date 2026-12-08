package com.designpatterns.fromzero.behavioral.p23_mediator.before;

/**
 * 【角色自我介绍：没有班长时的“蜘蛛网乱战下单页”（Before 反例）】
 *
 * 想象教室里没有班长维持秩序，4 个控件同学全把彼此的电话号码互留了一遍，谁一动就私自去拉扯别人：
 * 优惠券同学一换券，自己跑去叫积分同学刷积分、叫总价同学减钱、又叫提交按钮同学改状态……
 * 结果因为没人把控先后顺序：他竟然先拿还没打折的旧总价把积分刷了，再去改总价，
 * 顺手还把提交按钮误关成了不可点！画面瞬间乱成一锅粥。
 */
public class TangledCheckoutPage {

    /** 旧版优惠券控件：兜里硬塞了一大堆其他控件的引用，乱拉乱扯的源头。 */
    public static class CouponWidget {
        private double discount;
        /** 直接抓着积分、总价、按钮三个同学不放，形成密密麻麻的蜘蛛网依赖。 */
        private PointsWidget pointsWidget;
        private PriceWidget priceWidget;
        private SubmitButton submitButton;

        /** 把另外三个同学硬绑到优惠券同学身上。 */
        public void wire(PriceWidget priceWidget, PointsWidget pointsWidget, SubmitButton submitButton) {
            this.priceWidget = priceWidget;
            this.pointsWidget = pointsWidget;
            this.submitButton = submitButton;
        }

        /**
         * 顾客一选优惠券，蜘蛛网惨案当场爆发！
         */
        public void selectCoupon(double discount) {
            this.discount = discount;
            // 翻车点 1（顺序全乱了！）：还没把 30 元折扣减掉，就急急忙忙拿“旧总价 110 元”去刷了积分！
            pointsWidget.refreshWithPrice(priceWidget.getPayable());
            // 等积分都算完了，才慢半拍通知总价同学把 30 元减掉（变成 80 元），总价和积分彻底对不上了！
            priceWidget.applyDiscount(discount);
            // 翻车点 2：又直接去戳提交按钮，触发了按钮里互相打架的错误规则
            submitButton.onCouponChanged(discount);
        }

        public double getDiscount() {
            return discount;
        }
    }

    /** 旧版总价控件：自己偷偷写死默认运费 10 元。 */
    public static class PriceWidget {
        private final double goodsAmount;
        private double shippingFee = 10.0;
        private double discount = 0.0;

        public PriceWidget(double goodsAmount) {
            this.goodsAmount = goodsAmount;
        }

        /** 记录新的优惠券折扣。 */
        public void applyDiscount(double discount) {
            this.discount = discount;
        }

        /** 按「商品价 + 10 元运费 - 折扣」算出当前应付金额。 */
        public double getPayable() {
            return Math.max(0.0, goodsAmount + shippingFee - discount);
        }
    }

    /** 旧版积分控件：别人递啥价格过来就傻傻照着算。 */
    public static class PointsWidget {
        private int earnablePoints;

        /** 把别人塞过来的价格去掉小数变成积分（如果别人传的是旧价格，它就会算出错误积分）。 */
        public void refreshWithPrice(double payable) {
            this.earnablePoints = (int) Math.floor(payable);
        }

        public int getEarnablePoints() {
            return earnablePoints;
        }
    }

    /** 旧版提交按钮控件：自己私下写了一套跟别人打架的禁点逻辑。 */
    public static class SubmitButton {
        private boolean enabled = true;

        /**
         * 翻车现场：当年某位同事改按钮规则时忘了看全局，一发现用了优惠券反而把按钮灰掉了！
         */
        public void onCouponChanged(double discount) {
            // 只要优惠金额大于 0，按钮居然直接罢工（enabled = false），顾客用了券反倒买不了单！
            if (discount > 0) {
                this.enabled = false;
            }
        }

        public boolean isEnabled() {
            return enabled;
        }
    }
}
