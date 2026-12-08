package com.designpatterns.fromzero.creational.p05_abstract_factory.before;

/**
 * 【反面教材·零散小摊位 3】只卖弹窗的独立工厂（DialogFactory）。
 *
 * 同样不认识另外两家摊位；哪怕你前面刚买了深色按钮，这里随手传个 "light"，它也照样发个亮色弹窗给你！
 */
public final class DialogFactory {
    // private 构造方法 = 锁上大门，只允许用类名直接调用 create()
    private DialogFactory() {
    }

    // static 公共取货口：按传入的主题字符串造出深色或亮色弹窗
    public static Dialog create(String theme) {
        if ("dark".equals(theme)) {
            return new DarkDialog();
        } else if ("light".equals(theme)) {
            return new LightDialog();
        }
        // 不认识的主题字符串直接报错
        throw new IllegalArgumentException("未知弹窗主题: " + theme);
    }
}
