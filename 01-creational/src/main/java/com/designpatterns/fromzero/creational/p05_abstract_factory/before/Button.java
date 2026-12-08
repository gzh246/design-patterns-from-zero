package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【角色介绍·按钮家具的统一规格（反例包）】按钮接口（Button）。
 *
 * 页面上的三件套家具之一（按钮、输入框、弹窗）；不管是浅色还是深色按钮，
 * 都要能报出自己的配色主题（theme()）并把自己画到屏幕上（render()）。
 */
public interface Button {
    // 报出自己属于哪套配色主题（例如 "light" 亮色 或 "dark" 深色）
    String theme();

    // 把这个按钮画在屏幕上（这里用带颜色编码的字符串模拟渲染结果）
    String render();
}
