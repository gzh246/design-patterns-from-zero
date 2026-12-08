package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【角色介绍·白天亮色家具专卖店】整套交付“亮色三件套”的具体工厂（LightThemeFactory）。
 *
 * 只要走进这家专卖店，你抱走的按钮、输入框、弹窗保证清一色全是亮色系，绝对不会夹杂深色零件！
 */
public class LightThemeFactory implements ThemeFactory {
    // 交付亮色系按钮
    @Override
    public Button createButton() {
        return new LightButton();
    }

    // 交付亮色系输入框
    @Override
    public Input createInput() {
        return new LightInput();
    }

    // 交付亮色系弹窗
    @Override
    public Dialog createDialog() {
        return new LightDialog();
    }
}
