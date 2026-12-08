package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【角色介绍·弹窗家具的统一规格（反例包）】弹窗接口（Dialog）。
 *
 * 页面三件套里的第三件：用来弹出提示框；同样需要报出配色主题和渲染样式。
 */
public interface Dialog {
    // 报出这个弹窗属于哪套配色主题（"light" 或 "dark"）
    String theme();

    // 把弹窗画在屏幕上，返回它的配色样式字符串
    String render();
}
