package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after;

/**
 * 【加了防盗门的新版用户钱包】除了让优惠券守规矩，钱包自己也装上了两把安全锁！
 * 就算万一有人传了负数扣款、或者扣的钱比余额还多，钱包也会第一时间报警拦截，绝不糊里糊涂瞎扣钱或白送钱。
 */
public class UserAccount {

    // 钱包当前余额（会随扣款减少，所以不加 final）
    private double balance;

    // 开户构造方法：往新钱包里存入初始金额
    public UserAccount(double initialBalance) {
        this.balance = initialBalance;
    }

    // 安全扣款方法：先过两道安检门，全部合格才真正扣钱
    public void deductBalance(double amount) {
        // 安全锁 1：严禁扣负数！如果谁敢传 -20 进来，立刻抛异常拒绝，彻底堵死“倒贴余额”的漏洞
        if (amount < 0) {
            throw new IllegalArgumentException("扣款金额不能为负数: " + amount);
        }
        // 安全锁 2：检查钱够不够花，要扣的钱超过余额也立刻拦住，防止余额变成负数透支
        if (amount > balance) {
            throw new IllegalStateException("余额不足");
        }
        // 两道安检都通过了，放心地从余额里减去本次应付金额
        this.balance -= amount;
    }

    public double getBalance() {
        return balance;
    }
}
