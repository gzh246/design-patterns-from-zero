package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【角色介绍·亮色专卖店出品的输入框（重构后）】浅白底色（#FAFAFA）的亮色输入框。
 *
 * 由 LightThemeFactory 和亮色按钮、亮色弹窗成套打包供应，确保整页统一亮白清爽。
 */
public class LightInput implements Input {
    // 身份标签：属于亮色家族（"light"）
    @Override
    public String theme() {
        return "light";
    }

    // 画出浅白风格的输入框
    @Override
    public String render() {
        return "[LightInput:#FAFAFA]";
    }
}
