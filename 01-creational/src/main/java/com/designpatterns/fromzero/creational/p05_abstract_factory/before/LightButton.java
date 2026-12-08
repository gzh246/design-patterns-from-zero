package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【角色介绍·白天亮色按钮（反例包）】纯白底色（#FFFFFF）的按钮小零件。
 *
 * 在反例中它由零散的 ButtonFactory 单独售卖，很容易被粗心的调用方和深色零件混搭到同一个页面里。
 */
public class LightButton implements Button {
    // 亮出配色身份：我是亮色主题（"light"）
    @Override
    public String theme() {
        return "light";
    }

    // 画出纯白色风格的亮色按钮
    @Override
    public String render() {
        return "[LightButton:#FFFFFF]";
    }
}
