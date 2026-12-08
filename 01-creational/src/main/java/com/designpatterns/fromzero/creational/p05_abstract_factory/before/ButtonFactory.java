package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【反面教材·零散小摊位 1】只卖按钮的独立工厂（ButtonFactory）。
 *
 * 就像街边只卖椅子的单品摊位：它根本不管你待会儿要去哪儿买桌子和柜子，
 * 只管按你嘴里报的主题词给你一个深色或亮色按钮——于是买三件套时极其容易手滑配色串味！
 */
public final class ButtonFactory {
    // private 构造方法 = 把大门锁上，不准外面随便 new 工厂对象，直接用类名调用静态方法即可
    private ButtonFactory() {
    }

    // static = 不用先买工厂实例，直接喊 ButtonFactory.create("dark") 就能拿一个按钮
    public static Button create(String theme) {
        // 按客人报的主题字符串决定造深色还是亮色按钮
        if ("dark".equals(theme)) {
            return new DarkButton();
        } else if ("light".equals(theme)) {
            return new LightButton();
        }
        // 不认识的主题名字直接报错拦住
        throw new IllegalArgumentException("未知按钮主题: " + theme);
    }
}
