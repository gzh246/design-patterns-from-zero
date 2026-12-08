package com.designpatterns.fromzero.structural.p09_decorator.before;

import java.util.List;

/**
 * 【角色自我介绍 · 反面教材版（7 个死板组合类里的第 2 个）】
 * 嗨，我是硬生生写死的“短信 + 邮件”固定套餐杯！
 * 就像奶茶店老板为了卖“珍珠+椰果奶茶”，专门重新印了一个新配方类——
 * 你看我下面把发短信的代码又抄了一遍，哪天发短信的规矩改了，所有带短信的组合类都得挨个改！
 */
public class SmsAndEmailNotifier implements Notifier {
    private final List<String> sentLog;

    public SmsAndEmailNotifier(List<String> sentLog) {
        this.sentLog = sentLog;
    }

    @Override
    public void send(String message) {
        // 坑点：把短信和邮件写死绑在一起，既没法拆开，还把发短信的逻辑到处复制粘贴
        sentLog.add("SMS:" + message);
        sentLog.add("EMAIL:" + message);
    }
}
