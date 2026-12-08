package com.designpatterns.fromzero.structural.p09_decorator.after;

import java.util.List;
import java.util.Objects;

/**
 * 【角色自我介绍 · 装饰器重构版】嗨，我是奶茶店里的“布丁加料层”——App 推送装饰器！
 * 我和椰果层（EmailDecorator）一样，只管做好“发 App 推送”这一件事；
 * 客人想先加椰果再加布丁，还是先加布丁再加椰果，结账时随便套顺序，完全不用提前写排列组合类！
 */
public class PushDecorator extends NotifierDecorator {
    // 记事小本本，记录本层推送有没有发出去
    private final List<String> sentLog;

    // 接过内层娃娃交给父类保管，并确保小本本不是 null
    public PushDecorator(Notifier wrapped, List<String> sentLog) {
        super(wrapped);
        this.sentLog = Objects.requireNonNull(sentLog, "sentLog must not be null");
    }

    @Override
    public void send(String message) {
        // 第 1 步：先把消息递进套娃里层，让里头所有通知依次发完
        super.send(message);
        // 第 2 步：再在最外面叠加我这一层的 App 弹窗推送——干干净净，绝不碰旧类的源码！
        sentLog.add("PUSH:" + message);
    }
}
