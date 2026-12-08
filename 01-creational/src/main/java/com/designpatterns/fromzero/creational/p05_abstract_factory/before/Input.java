package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【角色介绍·输入框家具的统一规格（反例包）】输入框接口（Input）。
 *
 * 页面三件套里的第二件：用来让用户输入文字；同样需要报出配色主题和渲染样式。
 */
public interface Input {
    // 报出这个输入框属于哪套配色主题（"light" 或 "dark"）
    String theme();

    // 把输入框画在屏幕上，返回它的配色样式字符串
    String render();
}
