package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【角色介绍·弹窗家具统一规格（重构后）】抽象产品接口之三（Dialog）。
 *
 * 每一家同色系主题专卖店（ThemeFactory）成套交付的第三件家具。
 */
public interface Dialog {
    // 报出这个弹窗所属的主题配色名
    String theme();

    // 把弹窗画在屏幕上，返回样式描述
    String render();
}
