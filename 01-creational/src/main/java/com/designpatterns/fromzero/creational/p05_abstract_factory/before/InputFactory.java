package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【反面教材·零散小摊位 2】只卖输入框的独立工厂（InputFactory）。
 *
 * 它和 ButtonFactory、DialogFactory 互不认识，各卖各的！
 * 调用方要是不小心给它报了不一样的颜色，它照卖不误，完全拦不住界面混搭！
 */
public final class InputFactory {
    // private 构造方法 = 锁上大门，只允许通过静态方法拿货
    private InputFactory() {
    }

    // static 公共取货口：按传入的主题字符串造出对应配色的输入框
    public static Input create(String theme) {
        if ("dark".equals(theme)) {
            return new DarkInput();
        } else if ("light".equals(theme)) {
            return new LightInput();
        }
        // 乱填主题词时直接报错拒绝
        throw new IllegalArgumentException("未知输入框主题: " + theme);
    }
}
