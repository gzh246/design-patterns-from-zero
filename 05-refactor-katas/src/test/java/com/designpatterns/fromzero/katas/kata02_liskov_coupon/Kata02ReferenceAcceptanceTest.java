package com.designpatterns.fromzero.katas.kata02_liskov_coupon;

import com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.CheckoutSummary;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.Coupon;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.CouponCheckoutService;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.FixedAmountCoupon;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.InflationCoupon;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.PercentDiscountCoupon;
import com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.UserWallet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 【第 2 关 · 参考答案体检单（验收 reference/）】
 * 用和通关考卷完全一样的 3 个电商故事，验证参考答案的“守规矩优惠券 + 收银台夹板 + 钱包保险锁”三重防线全部满分！
 * 顺便带你读懂测试代码：assertEquals(期望值, 实际值, 0.001) 用来核对小数是否相等，
 * assertThrows(异常类型, () -> 操作) 用来确认系统遇到坏数据时确实拉响了警报！
 */
class Kata02ReferenceAcceptanceTest {

    @Test
    void inflationCouponClampsToZeroAndKeepsWalletIntact() {
        // 故事 1（膨胀券不再倒贴）：小明钱包里原本有 100 元零花钱，拿着“25 元 × 2 倍 = 50 元”的膨胀券去买 30 元玩具
        UserWallet wallet = new UserWallet(100.0);
        Coupon coupon = new InflationCoupon(25.0, 2.0);
        CouponCheckoutService service = new CouponCheckoutService();

        // 执行结账，拿到小账单 summary
        CheckoutSummary summary = service.checkout(wallet, coupon, 30.0);

        // 验收 1：膨胀券自己算出来的折后价必须托底成 0.0（不能再算出 -20.0 破坏父接口的 0 元底线！）
        assertEquals(0.0, coupon.applyDiscount(30.0), 0.001);
        // 验收 2：小账单上写着实付 0.0 元、剩余余额 100.0 元
        assertEquals(0.0, summary.payableAmount(), 0.001);
        assertEquals(100.0, summary.remainingBalance(), 0.001);
        // 验收 3：存钱罐真金白银纹丝不动还是 100.0 元，彻底告别“买东西反倒赚钱”的事故！
        assertEquals(100.0, wallet.getBalance(), 0.001);
    }

    @Test
    void standardCouponsSubstitutableUnderLsp() {
        // 故事 2（多种优惠券无缝互换）：满减券和打折券都遵守同一份 Coupon 合同，轮流插进同一套结账流程丝滑准确！
        UserWallet wallet = new UserWallet(100.0);
        CouponCheckoutService service = new CouponCheckoutService();

        // 第一单：买 30 元商品用“立减 10 元券” -> 实付 20 元，钱包从 100 元扣到 80 元
        CheckoutSummary fixed = service.checkout(wallet, new FixedAmountCoupon(10.0), 30.0);
        assertEquals(20.0, fixed.payableAmount(), 0.001);
        assertEquals(80.0, wallet.getBalance(), 0.001);

        // 第二单：买 50 元商品用“打八折券（0.8）” -> 实付 40 元，钱包从 80 元扣到 40 元
        CheckoutSummary percent = service.checkout(wallet, new PercentDiscountCoupon(0.8), 50.0);
        assertEquals(40.0, percent.payableAmount(), 0.001);
        assertEquals(40.0, wallet.getBalance(), 0.001);
    }

    @Test
    void guardsAgainstNegativeDeductionAndInvalidCoupons() {
        // 故事 3（全套坏人压力测试）：逐一派 5 位捣蛋鬼进攻钱包、优惠券和收银台，检验三层防线固若金汤！
        UserWallet wallet = new UserWallet(50.0);
        CouponCheckoutService service = new CouponCheckoutService();

        // 坏人 1：试图让钱包扣 -10 元来白嫖充值 -> 钱包立刻抛 IllegalArgumentException 拦住
        assertThrows(IllegalArgumentException.class, () -> wallet.deduct(-10.0));
        // 坏人 2：兜里只有 50 元却想扣 80 元 -> 钱包立刻抛 IllegalStateException 拒绝透支
        assertThrows(IllegalStateException.class, () -> wallet.deduct(80.0));
        // 坏人 3：试图造一张 1.5 倍“反向涨价打折券” -> 构造方法当场拒绝
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscountCoupon(1.5));
        // 坏人 4：拿 -1.0 元的负数商品去结账 -> 收银台大门直接拦住
        assertThrows(IllegalArgumentException.class, () -> service.checkout(wallet, new FixedAmountCoupon(5.0), -1.0));

        // 坏人 5（最后一道兜底测试）：假装外部写了一张不守规矩的“流氓券 ROGUE”，强行返回 -99.0！
        Coupon rogueCoupon = new Coupon() {
            @Override
            public String code() {
                // 流氓券的招牌名
                return "ROGUE";
            }

            @Override
            public double applyDiscount(double orderAmount) {
                // 故意破坏优惠券底线，硬返一个负数想倒充钱包！
                return -99.0;
            }
        };
        // 收银台的上下夹板强行把 -99.0 托底成 0.0 元，成功守住钱包里的 50.0 元！
        CheckoutSummary summary = service.checkout(wallet, rogueCoupon, 20.0);
        assertEquals(0.0, summary.payableAmount(), 0.001);
        assertEquals(50.0, wallet.getBalance(), 0.001);
    }
}
