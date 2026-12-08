package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【角色介绍·黑夜深色弹窗（反例包）】纯黑灰底色（#121212）的弹出提示框。
 *
 * 由零散的 DialogFactory 单独创建，若调用方把主题字拼错或漏改，就会错拿成亮色弹窗。
 */
public class DarkDialog implements Dialog {
    // 亮出配色身份：深色主题（"dark"）
    @Override
    public String theme() {
        return "dark";
    }

    // 画出暗黑深色风格的弹窗
    @Override
    public String render() {
        return "[DarkDialog:#121212]";
    }
}
