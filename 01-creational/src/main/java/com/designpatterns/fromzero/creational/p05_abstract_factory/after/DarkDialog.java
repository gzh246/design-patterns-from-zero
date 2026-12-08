package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【角色介绍·深色专卖店出品的弹窗（重构后）】黑灰底色（#121212）的深色弹窗。
 *
 * 只由 DarkThemeFactory 成套产出，保证和深色按钮、深色输入框风格严丝合缝！
 */
public class DarkDialog implements Dialog {
    // 身份标签：属于深色家族（"dark"）
    @Override
    public String theme() {
        return "dark";
    }

    // 画出暗黑风格的弹窗
    @Override
    public String render() {
        return "[DarkDialog:#121212]";
    }
}
