package com.designpatterns.fromzero.creational.p05_abstract_factory.after;

/**
 * 【正确示范·整屋装修师（重构后）】主题页面渲染器（ThemePageRenderer）。
 *
 * 用生活来打比方：
 * 以前装修房间要自己跑 3 家小摊、报 3 次颜色，一走神就买混；
 * 现在装修师只收你递过来的一张“专卖店门票（ThemeFactory）”，三件家具全在同一家店里一键提齐，
 * 从代码结构上就把“深色按钮配亮色弹窗”的尴尬彻底堵死！
 */
public class ThemePageRenderer {

    // 核心方法：只要选定一家专卖店（factory），就能成套摆出一整页配色和谐的界面
    public RenderedPage renderPage(ThemeFactory factory) {
        // 第 1 步（入口安检）：没递专卖店门票就不能开工，先拦下来报错
        if (factory == null) {
            throw new IllegalArgumentException("ThemeFactory 不能为空");
        }
        // 第 2 步（拆雷核心）：按钮、输入框、弹窗全从这同一家专卖店里拿，彻底告别手滑传错三次字符串！
        Button button = factory.createButton();
        Input input = factory.createInput();
        Dialog dialog = factory.createDialog();
        // 第 3 步：把成套领回来的三件家具装进一个“透明礼盒（RenderedPage）”交还给调用方
        return new RenderedPage(button, input, dialog);
    }

    // Java 的 record 就像一个“装好三件套的只读透明快递盒”：
    // 自动帮你生成构造方法、不可修改的字段，以及 button() / input() / dialog() 三个取出方法！
    public record RenderedPage(Button button, Input input, Dialog dialog) {
        // 颜值质检员：核对礼盒里的三件家具是不是同一个配色家族（从同一专卖店出来的一定是 true！）
        public boolean isCohesiveTheme() {
            return button.theme().equals(input.theme()) && button.theme().equals(dialog.theme());
        }
    }
}
