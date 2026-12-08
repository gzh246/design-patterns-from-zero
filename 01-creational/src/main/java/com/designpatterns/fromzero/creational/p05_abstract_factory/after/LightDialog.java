package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【角色介绍·亮色专卖店出品的弹窗（重构后）】浅灰白底色（#F5F5F5）的亮色弹窗。
 *
 * 只由 LightThemeFactory 成套产出，再也不会意外蹦进暗黑主题页面里吓用户一跳！
 */
public class LightDialog implements Dialog {
    // 身份标签：属于亮色家族（"light"）
    @Override
    public String theme() {
        return "light";
    }

    // 画出亮色风格的弹窗
    @Override
    public String render() {
        return "[LightDialog:#F5F5F5]";
    }
}
