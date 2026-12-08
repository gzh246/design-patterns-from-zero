package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【角色介绍·深色专卖店出品的输入框（重构后）】暗灰底色（#252526）的深色输入框。
 *
 * 由 DarkThemeFactory 和深色按钮、深色弹窗成套打包供应，夜晚看屏幕不刺眼。
 */
public class DarkInput implements Input {
    // 身份标签：属于深色家族（"dark"）
    @Override
    public String theme() {
        return "dark";
    }

    // 画出深灰暗黑风格的输入框
    @Override
    public String render() {
        return "[DarkInput:#252526]";
    }
}
