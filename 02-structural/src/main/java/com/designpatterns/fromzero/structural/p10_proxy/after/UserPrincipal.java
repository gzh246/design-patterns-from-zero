package com.designpatterns.fromzero.structural.p10_proxy.after;

import java.util.Objects;

/**
 * 【角色自我介绍 · 代理模式配件】嗨，我是进小区必须出示的“门禁通行证”！
 * Java 的 record 就像一张印好后不能涂改的小卡片，上面印着两样信息：
 * 1. username：你是谁（比如 "admin_chen" 或 "guest_li"）；
 * 2. admin：你是不是管理员（true 有最高通行权，false 只是普通访客）。
 */
public record UserPrincipal(String username, boolean admin) {
    // 印制通行证时的质检规则：名字绝不能留空（null），不然门卫记账都不知道写谁
    public UserPrincipal {
        Objects.requireNonNull(username, "username must not be null");
    }
}
