package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【反面教材 #05】跑去 3 家零散摊位自己配家具的页面（IndependentFactoryPage）。
 *
 * 用生活来打比方：
 * 你想给房间买一整套“深色家具三件套（按钮 + 输入框 + 弹窗）”，
 * 结果跑去 3 家互不认识的单品摊位，每家都要自己手动报一遍颜色。
 * 代码里没有任何规矩拦住你手滑报成 ("dark", "light", "light")——
 * 编译顺顺利利通过，运行也不报错，结果上线一看：黑乎乎的暗夜按钮旁边蹦出一个刺眼大白弹窗，彻底串味！
 */
public class IndependentFactoryPage {

    // 页面里摆着的三件家具（final 表示装进页面后就固定不动了）
    private final Button button;
    private final Input input;
    private final Dialog dialog;

    // 【爆雷构造方法】必须由调用方手动连传 3 次主题字符串，只要手滑漏改其中 1 个就立刻混搭穿帮！
    public IndependentFactoryPage(String buttonTheme, String inputTheme, String dialogTheme) {
        // 第 1 步：去按钮摊位单独买按钮（可能传了 "dark"）
        this.button = ButtonFactory.create(buttonTheme);
        // 第 2 步：去输入框摊位单独买输入框（万一手滑传成了 "light"，没人拦你！）
        this.input = InputFactory.create(inputTheme);
        // 第 3 步：去弹窗摊位单独买弹窗（同样传成 "light"，结果黑白大混搭！）
        this.dialog = DialogFactory.create(dialogTheme);
    }

    public Button getButton() {
        return button;
    }

    public Input getInput() {
        return input;
    }

    public Dialog getDialog() {
        return dialog;
    }

    // 颜值质检员：检查按钮、输入框、弹窗三件套的主题是不是同一个色系（只要有一件串色就返回 false）
    public boolean isCohesiveTheme() {
        return button.theme().equals(input.theme()) && button.theme().equals(dialog.theme());
    }
}
