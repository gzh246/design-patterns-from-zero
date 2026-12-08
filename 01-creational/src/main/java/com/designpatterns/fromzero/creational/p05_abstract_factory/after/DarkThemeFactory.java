package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【角色介绍·黑夜深色家具专卖店】整套交付“深色三件套”的具体工厂（DarkThemeFactory）。
 *
 * 只要走进这家专卖店，按钮、输入框、弹窗全部成套发深色暗黑版，绝不会混进刺眼大白框！
 */
public class DarkThemeFactory implements ThemeFactory {
    // 交付深色系按钮
    @Override
    public Button createButton() {
        return new DarkButton();
    }

    // 交付深色系输入框
    @Override
    public Input createInput() {
        return new DarkInput();
    }

    // 交付深色系弹窗
    @Override
    public Dialog createDialog() {
        return new DarkDialog();
    }
}
