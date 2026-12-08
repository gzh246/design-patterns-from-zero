package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【角色介绍·白天亮色弹窗（反例包）】浅灰白底色（#F5F5F5）的弹出提示框。
 *
 * 在反例测试中，正是它被粗心大意地和 DarkButton 混装到了同一个页面里！
 */
public class LightDialog implements Dialog {
    // 亮出配色身份：亮色主题（"light"）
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
