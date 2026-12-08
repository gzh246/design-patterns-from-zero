package com.designpatterns.fromzero.structural.p09_decorator.before;

import java.util.List;

/**
 * 【角色自我介绍 · 反面教材版（7 个死板组合类里的第 4 个）】
 * 嗨，我是硬生生写死的“邮件 + App 推送”固定套餐杯！
 * 只要客人提出一种新的小料搭配（不要短信，只要邮件和推送），
 * 在“不会动态套娃”的旧代码里，你就只能继续造新类、继续复制粘贴！
 */
public class EmailAndPushNotifier implements Notifier {
    private final List<String> sentLog;

    public EmailAndPushNotifier(List<String> sentLog) {
        this.sentLog = sentLog;
    }

    @Override
    public void send(String message) {
        // 先记一笔邮件，再记一笔推送；要是老板说想先推 App 再发邮件，还得再造一个新类！
        sentLog.add("EMAIL:" + message);
        sentLog.add("PUSH:" + message);
    }
}
