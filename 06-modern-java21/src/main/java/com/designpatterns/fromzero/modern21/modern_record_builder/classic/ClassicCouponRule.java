package com.designpatterns.fromzero.modern21.modern_record_builder.classic;

import java.util.Objects;

/**
 * 【老写法对照：传统建造者（Builder）优惠券规则】—— 请和 modern.ModernCouponRule 并排看！
 *
 * 用 10 岁孩子听得懂的话来说：
 * 我们只是想印一张“只写 4 条信息的优惠券小卡片”（券码、满多少能用、减多少钱、能不能叠着用），
 * 要求卡片印好之后绝对不能被篡改（只读），而且必须先检查规则合不合理再发卡。
 *
 * 在没有 Java 16 record 的年代，为了安全印出这么一张小卡片，你不得不自己动手写：
 * - 4 个只读字段 + 1 个藏起来的构造器
 * - 4 个读数据的 getXxx() 窗口方法
 * - equals（比对两张券是不是一模一样）、hashCode（算指纹）、toString（打印成文字）
 * - 外加一整套 Builder 填表小本子
 * 整整写了 100 来行“体力活代码”！
 * 提示：传统 Builder 并不是没用了——只有当一张订单有 10~16 个字段、且很多都能不填时，Builder 才真正值回票价。
 */
public final class ClassicCouponRule {

    // 下面 4 个字段都加了 final，就像用圆珠笔印在卡片上并塑封起来：一旦造好，谁也改不了
    private final String couponCode;
    private final double minOrderAmount;
    private final double discountAmount;
    private final boolean stackable;

    // 私有构造器：锁住大门不让外人随便 new，逼大家必须先走下面 Builder 的检查关卡
    private ClassicCouponRule(Builder builder) {
        // 把 Builder 小本子里抄好的 4 项数据，逐个封进不可修改的卡片里
        this.couponCode = builder.couponCode;
        this.minOrderAmount = builder.minOrderAmount;
        this.discountAmount = builder.discountAmount;
        this.stackable = builder.stackable;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public double getMinOrderAmount() {
        return minOrderAmount;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public boolean isStackable() {
        return stackable;
    }

    // 统一入口：先领一本空白的“优惠券填表小本子（Builder）”
    public static Builder builder() {
        return new Builder();
    }

    // 手写 equals：教 Java 怎么判断“两张优惠券卡片的内容是不是一模一样”
    @Override
    public boolean equals(Object o) {
        // 如果是同一张卡片自己跟自己比，肯定相等
        if (this == o) return true;
        // 如果对方压根不是优惠券卡片，直接判不等（顺手把 o 转成 that）
        if (!(o instanceof ClassicCouponRule that)) return false;
        // 4 个字段逐一核对，全部对得上才算同一条优惠规则
        return Double.compare(that.minOrderAmount, minOrderAmount) == 0
                && Double.compare(that.discountAmount, discountAmount) == 0
                && stackable == that.stackable
                && Objects.equals(couponCode, that.couponCode);
    }

    // 手写 hashCode：跟 equals 配套，用 4 个字段算出一个“数字指纹”，放进 HashMap/HashSet 才不会找丢
    @Override
    public int hashCode() {
        return Objects.hash(couponCode, minOrderAmount, discountAmount, stackable);
    }

    // 手写 toString：打印日志时能看懂卡片内容，而不是一串乱码般的内存地址
    @Override
    public String toString() {
        return "ClassicCouponRule[" +
                "couponCode=" + couponCode +
                ", minOrderAmount=" + minOrderAmount +
                ", discountAmount=" + discountAmount +
                ", stackable=" + stackable + ']';
    }

    /**
     * 内部“填表小本子”（Builder）：先一项项抄好资料，最后按 build() 盖章检查并出卡。
     */
    public static final class Builder {
        // 暂存还没盖章的草稿数据
        private String couponCode;
        private double minOrderAmount;
        private double discountAmount;
        private boolean stackable;

        // 填券码，然后把小本子自己（this）递回去，方便接着点点点连着写
        public Builder couponCode(String couponCode) {
            this.couponCode = couponCode;
            return this;
        }

        // 填满减门槛（比如满 100 元可用）
        public Builder minOrderAmount(double minOrderAmount) {
            this.minOrderAmount = minOrderAmount;
            return this;
        }

        // 填立减金额（比如减 20 元）
        public Builder discountAmount(double discountAmount) {
            this.discountAmount = discountAmount;
            return this;
        }

        // 填能不能和别的优惠券叠加使用
        public Builder stackable(boolean stackable) {
            this.stackable = stackable;
            return this;
        }

        // 最后一关“安检盖章”：全部规矩检查通过，才允许真正印出不可变的优惠券卡片
        public ClassicCouponRule build() {
            // 关卡 1：券码不能没写，也不能全是空格
            if (couponCode == null || couponCode.isBlank()) {
                throw new IllegalArgumentException("couponCode must not be blank");
            }
            // 关卡 2：门槛不能是负数、优惠不能 <= 0、也不能“满 10 减 20”把店赔光
            if (minOrderAmount < 0 || discountAmount <= 0 || discountAmount > minOrderAmount) {
                throw new IllegalArgumentException("Invalid coupon thresholds");
            }
            // 安检全部绿灯，正式交货！
            return new ClassicCouponRule(this);
        }
    }
}
