package com.designpatterns.fromzero.modern21.modern_record_builder.modern;

/**
 * 【新写法：Java 16 record（数据记录卡片）+ 紧凑构造器】
 *
 * 给 10 岁孩子的大白话解释：
 * - 什么是 record？它是一张“一行顶过去 30 行的小卡片”！你只要把 4 个格子的名字写在括号里，
 *       Java 就会自动帮你配齐：只读字段（印上就不能改）、全参构造器、读数据方法（couponCode() 等）、
 *       还有比较两张卡片一不一样（equals/hashCode）和打印文字（toString）。
 * - 对比旁边 ClassicCouponRule 的 100 来行样板，这里 20 行搞定，功能一模一样！
 * - 什么时候还得用老派 Builder？当对象像大订单一样有 10+ 个字段、而且好多都能不填或类型相同容易传反时，
 *       硬往 record 的长括号里塞十几个参数会把人看晕，那时才需要具名 Builder。
 */
public record ModernCouponRule(
        String couponCode,
        double minOrderAmount,
        double discountAmount,
        boolean stackable
) {
    // 这就是 Java 16 的“紧凑构造器”（Compact Constructor）：
    // 不用再抄一遍参数括号，大括号里先查规矩、清空格，大括号走完 Java 自动把值锁进卡片里！
    public ModernCouponRule {
        // 安检第 1 关：券码不能是空的，也不能只填了一串空格蒙混过关
        if (couponCode == null || couponCode.isBlank()) {
            throw new IllegalArgumentException("couponCode must not be blank");
        }
        // 安检第 2 关：门槛不能小于 0，折扣必须大于 0，而且不能“满 10 减 20”亏本倒贴
        if (minOrderAmount < 0 || discountAmount <= 0 || discountAmount > minOrderAmount) {
            throw new IllegalArgumentException("Invalid coupon thresholds");
        }
        // 顺手把券码两头多余的空格剪干净（改的是入参本身），大括号结束时 Java 会自动执行 this.couponCode = couponCode 等 4 句赋值
        couponCode = couponCode.trim();
    }
}
