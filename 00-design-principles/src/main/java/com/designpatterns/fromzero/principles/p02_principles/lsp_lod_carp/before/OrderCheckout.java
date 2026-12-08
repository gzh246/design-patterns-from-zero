package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before;

/**
 * 【老实巴交的收银结账台】它完全信任“所有 Coupon 爸爸和儿子都会遵守应付金额 >= 0 的规矩”。
 * 正因为收银台相信了这份承诺，一旦不守规矩的子类（膨胀券）混进来算出负数，这里就会立刻闹出倒贴钱的事故！
 */
public class OrderCheckout {

    // 结账下单：接过用户钱包、优惠券和商品原价，算完钱后直接从用户钱包扣款
    public double placeOrder(UserAccount user, Coupon coupon, double originalPrice) {
        // 第一步：把原价交给优惠券去算折后价（收银台默认算出来一定 >= 0，所以没有额外拦截负数）
        double finalPrice = coupon.calcPrice(originalPrice);
        // 第二步：【资损触发点】如果儿子违约返回了 -20.0，扣款 balance -= (-20.0) 负负得正，直接给顾客加了 20 元！
        user.deductBalance(finalPrice);
        // 返回最终算出来的实付金额
        return finalPrice;
    }
}
