package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【角色介绍·按钮家具统一规格（重构后）】抽象产品接口之一（Button）。
 *
 * 每一家“整套同色系专卖店”（ThemeFactory）造出来的按钮，都必须签这份统一规格，
 * 这样页面渲染器根本不用管它背后是亮色、深色还是护眼绿，直接画上去就行！
 */
public interface Button {
    // 报出这个按钮所属的主题配色名
    String theme();

    // 把按钮画在屏幕上，返回样式描述
    String render();
}
