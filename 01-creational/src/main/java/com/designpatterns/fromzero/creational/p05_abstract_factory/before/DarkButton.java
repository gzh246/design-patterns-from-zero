package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【角色介绍·黑夜深色按钮（反例包）】深灰黑底色（#1E1E1E）的按钮小零件。
 *
 * 在反例中它由 ButtonFactory 单独卖出去，一不留神就会和 LightDialog 拼出刺眼的“黑白拼盘”。
 */
public class DarkButton implements Button {
    // 亮出配色身份：我是深色主题（"dark"）
    @Override
    public String theme() {
        return "dark";
    }

    // 画出深色暗黑风格的按钮
    @Override
    public String render() {
        return "[DarkButton:#1E1E1E]";
    }
}
