package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【角色介绍·输入框家具统一规格（重构后）】抽象产品接口之二（Input）。
 *
 * 每一家同色系主题专卖店（ThemeFactory）成套交付的第二件家具。
 */
public interface Input {
    // 报出这个输入框所属的主题配色名
    String theme();

    // 把输入框画在屏幕上，返回样式描述
    String render();
}
