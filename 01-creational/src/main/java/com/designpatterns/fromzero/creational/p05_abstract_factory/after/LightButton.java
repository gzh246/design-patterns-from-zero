package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【角色介绍·亮色专卖店出品的按钮（重构后）】纯白底色（#FFFFFF）的亮色按钮。
 *
 * 它只在 LightThemeFactory（亮色专卖店）里和亮色输入框、亮色弹窗一起成套出货，绝不串色！
 */
public class LightButton implements Button {
    // 身份标签：属于亮色家族（"light"）
    @Override
    public String theme() {
        return "light";
    }

    // 画出纯白色风格的按钮
    @Override
    public String render() {
        return "[LightButton:#FFFFFF]";
    }
}
