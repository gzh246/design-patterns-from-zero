package com.designpatterns.fromzero.behavioral.p18_chain.after;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 【角色自我介绍】我是游客手里拿着的“游乐园安检通关表”（下单请求对象）。
 *
 * 生活比喻：游客要穿过游乐园的 5 道安检门，不可能每到一道门都临时问七八个问题。
 * 我们提前把所有要查的信息（谁来的、登没登录、地址、库存、买几个、限购数、风控、实名）
 * 全工整地写在这张通关表上，游客拿着表一道门一道门往里递！
 * 表的背面还附带一块“盖章区”（trace），每经过一道安检门就会盖一个戳，方便事后复盘。
 */
public class OrderRequest {

    // 顾客编号（谁来下单的）
    private final String userId;
    // 是否已经登录账号（true 表示已登录，false 表示还没登录）
    private final boolean loggedIn;
    // 是否填好了收货地址
    private final boolean hasAddress;
    // 仓库里这件商品目前还剩多少件库存
    private final int stock;
    // 顾客这次打算买几件
    private final int quantity;
    // 活动规定每人最多能买几件（限购上限）
    private final int purchaseLimit;
    // 风控系统有没有发现这笔订单像可疑黄牛/盗刷（true 表示有高风险）
    private final boolean highRisk;
    // 顾客有没有完成实名认证（给新增的“实名安检门”查验用）
    private final boolean realNameVerified;
    // 通关盖章记录本：每走到一道安检门，就在这里留下一枚印章名字
    private final List<String> trace = new ArrayList<>();

    public OrderRequest(String userId,
                        boolean loggedIn,
                        boolean hasAddress,
                        int stock,
                        int quantity,
                        int purchaseLimit,
                        boolean highRisk,
                        boolean realNameVerified) {
        this.userId = userId;
        this.loggedIn = loggedIn;
        this.hasAddress = hasAddress;
        this.stock = stock;
        this.quantity = quantity;
        this.purchaseLimit = purchaseLimit;
        this.highRisk = highRisk;
        this.realNameVerified = realNameVerified;
    }

    public String getUserId() {
        return userId;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public boolean isHasAddress() {
        return hasAddress;
    }

    public int getStock() {
        return stock;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getPurchaseLimit() {
        return purchaseLimit;
    }

    public boolean isHighRisk() {
        return highRisk;
    }

    public boolean isRealNameVerified() {
        return realNameVerified;
    }

    /** 安检门专用盖章动作：每来检查一次，就在表背面留下一枚印章名字。 */
    public void recordStep(String stepName) {
        trace.add(stepName);
    }

    public List<String> getTrace() {
        return Collections.unmodifiableList(trace);
    }
}
