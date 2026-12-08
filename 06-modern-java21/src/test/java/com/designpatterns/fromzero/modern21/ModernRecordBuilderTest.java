package com.designpatterns.fromzero.modern21;

import com.designpatterns.fromzero.modern21.modern_record_builder.classic.ClassicCouponRule;
import com.designpatterns.fromzero.modern21.modern_record_builder.modern.ModernCouponRule;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 【教学对照测试 1：老派 Builder 填表 vs Java 16 record 数据小卡片】
 * 这个小剧场专门验证两件事：
 * 1. 用 20 行的 record 印出来的优惠券卡片，和 100 行的传统 Builder 效果一模一样；
 * 2. record 里的紧凑构造器同样像严格的门卫，不合规矩的假券一张也别想混进去！
 */
class ModernRecordBuilderTest {

    @Test
    void recordCompactConstructor_replacesSimpleImmutableBuilderBoilerplate() {
        // 第 1 幕：先用老办法（Builder 填表小本子）一项项填好，盖章印出一张“满 100 减 20、不可叠加”的优惠券
        ClassicCouponRule classic = ClassicCouponRule.builder()
                .couponCode("SAVE20")
                .minOrderAmount(100.0)
                .discountAmount(20.0)
                .stackable(false)
                .build();

        // 第 2 幕：再用新办法（Java 16 record 数据小卡片）一行造卡！
        // 故意在券码前后多敲两个空格 " SAVE20 "，考考紧凑构造器会不会先把空格剪干净再锁进卡片
        ModernCouponRule modern = new ModernCouponRule(" SAVE20 ", 100.0, 20.0, false);

        // 第 3 幕：把老卡片和新卡片并排摆在桌上，4 个格子逐一核对（注意 record 读数据直接叫 couponCode()，不用写 get）
        // 核对第 1 格：券码都被整理成了干干净净的 "SAVE20"
        assertEquals(classic.getCouponCode(), modern.couponCode());
        // 核对第 2 格：满减门槛都是 100.0 元
        assertEquals(classic.getMinOrderAmount(), modern.minOrderAmount(), 0.001);
        // 核对第 3 格：立减金额都是 20.0 元
        assertEquals(classic.getDiscountAmount(), modern.discountAmount(), 0.001);
        // 核对第 4 格：是否可叠加都是 false
        assertEquals(classic.isStackable(), modern.stackable());
        // 加试一题（验证 record 自带的 equals）：新印一张内容相同的卡片，Java 自动认出它俩是同一条规则！
        assertEquals(new ModernCouponRule("SAVE20", 100.0, 20.0, false), modern);
    }

    @Test
    void recordCompactConstructor_enforcesValidationInvariants() {
        // 第 4 幕：派出 3 个捣蛋鬼来闯关，验证紧凑构造器会当场把它们全拦在门外并抛出异常
        // 捣蛋鬼 1：券码全是空格（空白券）-> 拦下！
        assertThrows(IllegalArgumentException.class, () -> new ModernCouponRule(" ", 100.0, 20.0, false));
        // 捣蛋鬼 2：满 10 块却减 20 块（倒贴赔本券）-> 拦下！
        assertThrows(IllegalArgumentException.class, () -> new ModernCouponRule("BAD", 10.0, 20.0, false));
        // 捣蛋鬼 3：优惠 0 块钱（等于没减的空头券）-> 拦下！
        assertThrows(IllegalArgumentException.class, () -> new ModernCouponRule("ZERO", 100.0, 0.0, false));
    }
}
