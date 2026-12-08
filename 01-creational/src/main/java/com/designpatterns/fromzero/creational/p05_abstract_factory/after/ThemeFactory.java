package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【正确示范·抽象工厂总合同 #05】整套同色系家具专卖店的开店合同（ThemeFactory）。
 *
 * 用生活来打比方：
 * 与其跑 3 个零散小摊买家具导致手滑配色混搭，不如直接进一家“同色系家具专卖店”！
 * 只要签了这份专卖店合同，每一家店都必须把“按钮 + 输入框 + 弹窗”这同一色系的三件套一起包圆。
 *
 * 【给小朋友的 10 秒记住口诀（二维表格法则）】
 * • 加一整套新配色专卖店（加一行，如护眼绿主题）超轻松：新建一家店就行，老代码一行不动！
 * • 给所有专卖店硬加第 4 种新家具（加一列，如进度条）会很麻烦：必须改这份总合同和每一家老专卖店！
 */
public interface ThemeFactory {
    // 造出本店配色家族的按钮
    Button createButton();

    // 造出本店配色家族的输入框
    Input createInput();

    // 造出本店配色家族的弹窗
    Dialog createDialog();
}
