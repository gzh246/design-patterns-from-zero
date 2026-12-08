package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【角色介绍·白天亮色输入框（反例包）】浅白底色（#FAFAFA）的文字输入框。
 *
 * 由零散的 InputFactory 单独创建，无法约束它和按钮、弹窗保持同一套主题。
 */
public class LightInput implements Input {
    // 亮出配色身份：亮色主题（"light"）
    @Override
    public String theme() {
        return "light";
    }

    // 画出亮色风格的输入框
    @Override
    public String render() {
        return "[LightInput:#FAFAFA]";
    }
}
