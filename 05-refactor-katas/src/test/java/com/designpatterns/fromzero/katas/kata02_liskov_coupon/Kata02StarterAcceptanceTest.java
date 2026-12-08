package com.designpatterns.fromzero.katas.kata02_liskov_coupon;

import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.CheckoutSummary;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.Coupon;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.CouponCheckoutService;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.FixedAmountCoupon;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.InflationCoupon;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.PercentDiscountCoupon;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.UserWallet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 【第 2 关 · 你的通关考卷（验收 starter/，运行 mvn test -Pverify-starter 批改）】
 * 想拿到第 2 关满分，你需要同时修好三道防线：膨胀券的 0 元托底、钱包的负数与透支拦截、收银台的流氓券夹板！
 * 下面哪道考题报红，就按它的故事提示回到对应类里补洞即可。
 */
class Kata02StarterAcceptanceTest {

    @Test
    void inflationCouponClampsToZeroAndKeepsWalletIntact() {
        // 考题 1（堵住大促薅羊毛漏洞）：小明兜里 100 元，拿 50 元膨胀券（25 × 2）买 30 元玩具。
        // 正确结果：玩具最多免单（应付 0.0 元），小明钱包原封不动还是 100.0 元，绝不能变成 120 元！
        // 如果这里报红：检查 InflationCoupon.applyDiscount 有没有用 Math.max(0.0, ...) 托住底。
        UserWallet wallet = new UserWallet(100.0);
        Coupon coupon = new InflationCoupon(25.0, 2.0);
        CouponCheckoutService service = new CouponCheckoutService();

        CheckoutSummary summary = service.checkout(wallet, coupon, 30.0);

        // 既检查膨胀券自己算出来的数字是 0.0，也检查账单和钱包余额都是稳稳的 100.0
        assertEquals(0.0, coupon.applyDiscount(30.0), 0.001);
        assertEquals(0.0, summary.payableAmount(), 0.001);
        assertEquals(100.0, summary.remainingBalance(), 0.001);
        assertEquals(100.0, wallet.getBalance(), 0.001);
    }

    @Test
    void standardCouponsSubstitutableUnderLsp() {
        // 考题 2（好券照常顺滑替换）：验证重构后满减券和打折券都能无缝插进同一套结账流程，
        // 换上任何一张守规矩的优惠券，收银台都能照常算准账，不会被某个子类暗算！
        UserWallet wallet = new UserWallet(100.0);
        CouponCheckoutService service = new CouponCheckoutService();

        // 第一单：买 30 元商品用“减 10 元券” -> 实付 20 元，钱包 100 - 20 = 80 元
        CheckoutSummary fixed = service.checkout(wallet, new FixedAmountCoupon(10.0), 30.0);
        assertEquals(20.0, fixed.payableAmount(), 0.001);
        assertEquals(80.0, wallet.getBalance(), 0.001);

        // 第二单：买 50 元商品用“打八折券（0.8）” -> 实付 40 元，钱包 80 - 40 = 40 元
        CheckoutSummary percent = service.checkout(wallet, new PercentDiscountCoupon(0.8), 50.0);
        assertEquals(40.0, percent.payableAmount(), 0.001);
        assertEquals(40.0, wallet.getBalance(), 0.001);
    }

    @Test
    void guardsAgainstNegativeDeductionAndInvalidCoupons() {
        // 考题 3（层层把关大考）：轮番派 5 位“捣蛋鬼”来攻打你的钱包和收银台！
        // 如果这里报红：看看是哪一行 assertThrows 没拦住，或最后“流氓优惠券”没被收银台夹板钳成 0 元。
        UserWallet wallet = new UserWallet(50.0);
        CouponCheckoutService service = new CouponCheckoutService();

        // 捣蛋 1：直接让钱包扣 -10 元企图白嫖充值 -> 钱包必须抛 IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> wallet.deduct(-10.0));
        // 捣蛋 2：钱包只有 50 元却想扣 80 元 -> 钱包必须抛 IllegalStateException 拒绝透支
        assertThrows(IllegalStateException.class, () -> wallet.deduct(80.0));
        // 捣蛋 3：想造一张 1.5 倍“反向涨价打折券” -> 构造方法必须抛 IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscountCoupon(1.5));
        // 捣蛋 4：拿着 -1.0 元的负数商品去结账 -> 收银台必须抛 IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> service.checkout(wallet, new FixedAmountCoupon(5.0), -1.0));

        // 捣蛋 5（终极大考）：假装外面有个不守规矩的程序员写了一张“流氓券 ROGUE”，不管原价多少都硬返 -99.0！
        Coupon rogueCoupon = new Coupon() {
            @Override
            public String code() {
                // 这张流氓券的代号
                return "ROGUE";
            }

            @Override
            public double applyDiscount(double orderAmount) {
                // 故意破坏优惠券底线，强行返回负数企图倒扣钱包！
                return -99.0;
            }
        };
        // 哪怕遇到了这张流氓券，你的收银台夹板也必须把它钳成 0.0 元，死死保住钱包里的 50.0 元！
        CheckoutSummary summary = service.checkout(wallet, rogueCoupon, 20.0);
        assertEquals(0.0, summary.payableAmount(), 0.001);
        assertEquals(50.0, wallet.getBalance(), 0.001);
    }
}
