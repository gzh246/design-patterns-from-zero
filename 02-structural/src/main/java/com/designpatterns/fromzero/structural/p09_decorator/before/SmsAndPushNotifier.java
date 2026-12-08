package com.designpatterns.fromzero.structural.p09_decorator.before;

import java.util.List;

/**
 * 【角色自我介绍 · 反面教材版（7 个死板组合类里的第 3 个）】
 * 嗨，我是硬生生写死的“短信 + App 推送”固定套餐杯！
 * 仅仅因为客人想把“椰果（邮件）”换成“布丁（推送）”，程序员就被迫又新写一个类，
 * 再把发短信的代码重新抄一遍——才 3 种料就已经累得喘不过气了！
 */
public class SmsAndPushNotifier implements Notifier {
    private final List<String> sentLog;

    public SmsAndPushNotifier(List<String> sentLog) {
        this.sentLog = sentLog;
    }

    @Override
    public void send(String message) {
        // 又一次复制粘贴发短信，再顺手追加一条 App 推送，顺序写死根本不能调换
        sentLog.add("SMS:" + message);
        sentLog.add("PUSH:" + message);
    }
}
