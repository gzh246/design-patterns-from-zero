package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before;

/**
 * 【不设防的老版用户钱包】专门用来保管顾客账户里还剩多少钱。
 * 它太单纯了，完全没想到会有人传个“负数金额”过来扣款，结果一减负数就变成了白白送钱！
 */
public class UserAccount {

    // 钱包当前余额（每次扣钱会变，所以这里不能加 final 贴封条）
    private double balance;

    // 开户构造方法：给新钱包放进一笔初始启动资金（比如 100.0 元）
    public UserAccount(double initialBalance) {
        this.balance = initialBalance;
    }

    /**
     * 从钱包里扣钱：它默认外面传进来的 amount 一定是 >= 0 的正数，完全没对负数做检查。
     */
    public void deductBalance(double amount) {
        // 【隐患所在】如果 amount 是 -20.0，100.0 - (-20.0) 就会变成 120.0，顾客越买越有钱！
        this.balance -= amount;
    }

    public double getBalance() {
        return balance;
    }
}
