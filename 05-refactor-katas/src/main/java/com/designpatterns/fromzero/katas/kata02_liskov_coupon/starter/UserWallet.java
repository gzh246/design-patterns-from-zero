package com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter;

/**
 * 【第 2 关练手场 · 忘了上锁的“电子存钱罐”（钱包）】
 * 你好呀！我是顾客的电子钱包，里面存着用户的零花钱 balance。
 * 可我现在心太大了，扣款方法 deduct 根本不看数字正负也不看余额够不够：
 * 小学数学教过“负负得正”——如果别人传个 -20.0 让我扣，100 - (-20) 就变成 120 元，
 * 扣钱愣是扣成了“商店倒贴充值”，而且余额只有 50 元时竟然也能透支扣掉 80 元！
 */
public class UserWallet {

    // 存钱罐当前剩余的零花钱（元）
    private double balance;

    public UserWallet(double initialBalance) {
        // TODO [给你的小线索]: 刚开钱包时，初始余额能不能是负数或非法小数呢？
        this.balance = initialBalance;
    }

    public double getBalance() {
        return balance;
    }

    public void deduct(double amount) {
        // TODO [给你的小线索]: 我是管真金白银的最后一道铁门！千万不能盲目相信外面传进来的 amount！
        // TODO [给你的小线索]: 1）如果 amount < 0（或是非法小数），要立刻抛 IllegalArgumentException，绝不让“扣负数”变成“白送钱”！
        // TODO [给你的小线索]: 2）如果 amount > balance（钱不够花啦），要抛 IllegalStateException 拦住，绝不允许透支！
        this.balance -= amount;
    }
}
