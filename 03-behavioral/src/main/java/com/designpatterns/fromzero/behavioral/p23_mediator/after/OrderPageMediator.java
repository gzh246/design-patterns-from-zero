package com.designpatterns.fromzero.behavioral.p23_mediator.after;

import java.util.Objects;

/**
 * 【角色自我介绍：下单页的“全能班长 / 塔台调度员”（具体中介者）】
 *
 * 全页面上只有班长一个人同时认识全部 6 个同学！
 * 原本 6 个同学互相拉扯的“蜘蛛网”，现在变成了一朵整整齐齐的“向日葵（星型结构）”：
 * 班长站在正中间，6 个同学围成一圈只跟班长说话。
 * 每当有同学举手汇报变动，班长就按铁打不变的顺序依次下令：
 * ① 先算运费 → ② 再算总价 → ③ 再刷积分 → ④ 最后决定按钮亮不亮，再也不会乱套！
 */
public class OrderPageMediator implements Mediator {

    /** 班长花名册上的 6 个同学：优惠券、地址、运费、总价、积分、提交按钮。 */
    private final CouponComponent coupon;
    private final AddressComponent address;
    private final ShippingComponent shipping;
    private final PriceComponent price;
    private final PointsComponent points;
    private final SubmitButtonComponent submitButton;

    /**
     * 班长上任仪式：一口气完成“记花名册 → 塞电话条 → 全班对齐初态”三件大事！
     */
    public OrderPageMediator(CouponComponent coupon,
                             AddressComponent address,
                             ShippingComponent shipping,
                             PriceComponent price,
                             PointsComponent points,
                             SubmitButtonComponent submitButton) {
        // 第 1 步（班长记下花名册）：确认 6 位同学全都到齐（不能有 null），把他们全装进班长脑袋里
        this.coupon = Objects.requireNonNull(coupon);
        this.address = Objects.requireNonNull(address);
        this.shipping = Objects.requireNonNull(shipping);
        this.price = Objects.requireNonNull(price);
        this.points = Objects.requireNonNull(points);
        this.submitButton = Objects.requireNonNull(submitButton);

        // 第 2 步（超级关键！班长把自己的电话号码挨个塞给每个同学）：
        // 少了这 6 行 setMediator(this)，同学兜里的班长号码就是空的（null），
        // 待会儿顾客改地址或选优惠券时，同学就算举手喊破喉咙，班长也根本收不到报告！
        coupon.setMediator(this);
        address.setMediator(this);
        shipping.setMediator(this);
        price.setMediator(this);
        points.setMediator(this);
        submitButton.setMediator(this);

        // 第 3 步（开场先整一次队）：页面刚打开时就按标准顺序同步一遍（比如还没填地址，先把提交按钮灰掉）
        syncAll();
    }

    /**
     * 班长的值班电话：不管哪个同学打来电话，都在这里统一接听、统一排队调度！
     */
    @Override
    public void changed(PageComponent source) {
        // 先听听电话那头到底是谁（用 source == xxx 认出打报告的同学）
        if (source == address) {
            // 情况 A：地址同学说“地址变啦！”
            // 班长立刻按铁顺序发号施令：① 先叫运费同学重算快递费 → ② 再依次算总价、刷积分、看按钮
            shipping.recalculate(address.getRegion());
            syncPricePointsAndSubmit();
        } else if (source == coupon) {
            // 情况 B：优惠券同学说“换了一张券！”
            // 换券不影响快递费，所以跳过第 ① 步，直接走 ② 算总价 → ③ 刷积分 → ④ 看按钮
            syncPricePointsAndSubmit();
        }
    }

    /**
     * 全班从头到尾同步一遍（用于刚进入下单页时的初始对齐）。
     */
    private void syncAll() {
        // 先按当前地址算一遍默认运费，再把后面的总价、积分、按钮全对齐
        shipping.recalculate(address.getRegion());
        syncPricePointsAndSubmit();
    }

    /**
     * 班长手里铁打不动的“三连击更新链”（彻底消灭反例里算错顺序的大事故！）。
     */
    private void syncPricePointsAndSubmit() {
        // 第 ② 步：先把最新运费和优惠券交过去，算出顾客最新应付总价
        price.recalculate(shipping.getShippingFee(), coupon.getDiscount());
        // 第 ③ 步：拿着刚刚出炉的最新总价去刷新积分（绝不会拿过期旧总价去算！）
        points.refresh(price.getPayable());
        // 第 ④ 步：最后检查“地址填好了吗 + 总价正常吗”，决定“提交订单”按钮亮绿灯还是亮红灯
        submitButton.updateState(address.hasValidAddress(), price.getPayable());
    }
}
