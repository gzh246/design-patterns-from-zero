package com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference;

/**
 * 【第 2 关参考答案 · 上了双重密码锁的电子存钱罐（钱包）】
 * 这就是很实用的“层层把关”思路：就算外面的优惠券和收银台都已经检查过钱数了，
 * 钱包作为看管真金白银的最后一道保险柜，也绝不盲信上游，自己必须守住两条铁规矩：
 * 1. 扣款额不能是负数（彻底杜绝“负负得正、扣钱变充值”的资损事故）。
 * 2. 扣款额不能超过当前余额（兜里只有 50 块，绝不让花 80 块）。
 */
public class UserWallet {

    // 存钱罐里的当前余额，设为 private 防止外面不走 deduct 直接乱改数字
    private double balance;

    public UserWallet(double initialBalance) {
        // 开户安检：刚建存钱罐时不能倒欠钱（不能传负数或非法小数）
        if (initialBalance < 0 || Double.isNaN(initialBalance) || Double.isInfinite(initialBalance)) {
            throw new IllegalArgumentException("初始余额不能为负数");
        }
        this.balance = initialBalance;
    }

    public double getBalance() {
        return balance;
    }

    public void deduct(double amount) {
        // 防线 1（防倒充）：把负数或者算出错产生的非法小数挡在门外，防止 balance -= (-20) 变成白加 20 块！
        if (amount < 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("扣款金额不能为负数: " + amount);
        }
        // 防线 2（防透支）：要扣的钱比余额还多，说明当前状态付不起，抛 IllegalStateException 拒绝交易
        if (amount > balance) {
            throw new IllegalStateException("余额不足，当前余额=" + balance + "，应付=" + amount);
        }
        // 两道锁都通过，才安全扣款
        this.balance -= amount;
    }
}
