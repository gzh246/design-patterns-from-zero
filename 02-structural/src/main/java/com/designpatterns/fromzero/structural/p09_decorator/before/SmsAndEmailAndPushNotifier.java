package com.designpatterns.fromzero.structural.p09_decorator.before;

import java.util.List;

/**
 * 【角色自我介绍 · 反面教材版（7 个死板组合类里的第 5 个）】
 * 嗨，我是“短信 + 邮件 + App 推送”全家桶套餐杯！
 * 算一笔可怕的数学账：奶茶店只有 3 种小料时，全组合就要提前写 2^3 - 1 = 7 个类；
 * 如果老板明天加 1 种新料（比如钉钉通知），组合类会直接翻倍暴涨到 15 个；
 * 加到 10 种料？1023 个类！这就是编程界让人闻风丧胆的“类爆炸”！
 */
public class SmsAndEmailAndPushNotifier implements Notifier {
    private final List<String> sentLog;

    public SmsAndEmailAndPushNotifier(List<String> sentLog) {
        this.sentLog = sentLog;
    }

    @Override
    public void send(String message) {
        // 把三种渠道的代码硬塞在同一个方法里按固定顺序连发，毫无弹性可言
        sentLog.add("SMS:" + message);
        sentLog.add("EMAIL:" + message);
        sentLog.add("PUSH:" + message);
    }
}
