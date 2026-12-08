package com.designpatterns.fromzero.katas.kata02_liskov_coupon;

import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.CheckoutSummary;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.Coupon;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.CouponCheckoutService;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.InflationCoupon;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.UserWallet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 【第 2 关 · 案发现场取证本（坏味道复现测试）】
 * 默认 mvn test 会通过本测试——它专门用来在重构前重演“双十一膨胀券薅羊毛事故”：
 * 因为膨胀券破坏了优惠券“折后不能小于 0”的底线、钱包又没拦住负数，顾客买 30 元商品竟然净赚 20 元！
 */
class Kata02StarterSmellTest {

    @Test
    void reproducesLspViolationCausingNegativePayableAndBalanceInflation() {
        // 故事现场：小明钱包里有 100 元零花钱，领了一张“25 元 × 2 倍 = 50 元”的膨胀券
        UserWallet wallet = new UserWallet(100.0);
        Coupon inflationCoupon = new InflationCoupon(25.0, 2.0);
        CouponCheckoutService service = new CouponCheckoutService();

        // 小明拿这张 50 元膨胀券去买一个只要 30 元的乐高玩具
        CheckoutSummary summary = service.checkout(wallet, inflationCoupon, 30.0);

        // 事故实锤 1：膨胀券直接算了 30 - 50 = -20.0 元，竟然出现了负数应付金额！
        assertEquals(-20.0, summary.payableAmount(), 0.001);
        // 事故实锤 2：钱包傻傻执行 100 - (-20) = 120.0 元，小明免费拿了玩具，兜里还平白多出 20 块钱！
        assertEquals(120.0, wallet.getBalance(), 0.001);
    }
}
