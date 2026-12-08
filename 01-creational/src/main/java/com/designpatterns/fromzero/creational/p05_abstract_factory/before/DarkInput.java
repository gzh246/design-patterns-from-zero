package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【角色介绍·黑夜深色输入框（反例包）】深灰底色（#252526）的文字输入框。
 *
 * 由零散的 InputFactory 单独创建，和其他组件的主题是否一致全靠调用方自己别手抖。
 */
public class DarkInput implements Input {
    // 亮出配色身份：深色主题（"dark"）
    @Override
    public String theme() {
        return "dark";
    }

    // 画出暗黑深色风格的输入框
    @Override
    public String render() {
        return "[DarkInput:#252526]";
    }
}
