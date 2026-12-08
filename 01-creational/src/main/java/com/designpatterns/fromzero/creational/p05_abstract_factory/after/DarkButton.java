package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【角色介绍·深色专卖店出品的按钮（重构后）】暗黑底色（#1E1E1E）的深色按钮。
 *
 * 只由 DarkThemeFactory（深色专卖店）和深色输入框、深色弹窗成套出货，保证整页酷黑统一！
 */
public class DarkButton implements Button {
    // 身份标签：属于深色家族（"dark"）
    @Override
    public String theme() {
        return "dark";
    }

    // 画出深灰黑风格的按钮
    @Override
    public String render() {
        return "[DarkButton:#1E1E1E]";
    }
}
