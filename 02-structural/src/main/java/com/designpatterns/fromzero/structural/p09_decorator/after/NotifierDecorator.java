package com.designpatterns.fromzero.structural.p09_decorator.after;

import java.util.Objects;

/**
 * 【角色自我介绍 · 装饰器模式灵魂骨架】嗨，我是所有“奶茶加料壳 / 套娃外壳”的总模板（抽象装饰器）！
 * 很多新手学装饰器卡壳，其实秘密就藏在我的“双重身份”里：
 * 1. 对外【穿同一件衣服】implements Notifier —— 我外面长得和奶茶一模一样，所以别人还能继续往我外面再套一层；
 * 2. 对内【肚子里包着一个】protected final Notifier wrapped —— 我肚子里装着上一层娃娃（可能是原味短信，也可能是别的加料壳）。
 * 一句话记住：因为“自己也是 Notifier，肚子里又包着一个 Notifier”，俄罗斯套娃才能无限层、随便换顺序地套下去！
 */
public abstract class NotifierDecorator implements Notifier {
    // 超级关键：肚子里装的类型必须写抽象接口 Notifier，绝不能写死成 SmsNotifier！
    // 为什么？如果写死成 SmsNotifier，就只能包一层，套不了第二层、第三层娃了！
    protected final Notifier wrapped;

    // 造一个空壳套娃时，必须把里面的内层娃娃塞进来；如果传了 null（空壳子），当场报错拒绝
    protected NotifierDecorator(Notifier wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "wrapped notifier must not be null");
    }

    @Override
    public void send(String message) {
        // 模板默认动作：先把话原封不动传给肚子里的内层娃娃去执行，具体的加料动作交给各个小料子类去补！
        wrapped.send(message);
    }
}
