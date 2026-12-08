package com.designpatterns.fromzero.structural.p09_decorator.before;

import java.util.List;

/**
 * 【角色自我介绍 · 反面教材版（7 个死板组合类里的第 1 个）】
 * 嗨，我是“只发短信”的原味奶茶！
 * 在没学装饰器模式之前，奶茶店不会现场“加料”，
 * 老板只能傻傻地把“纯原味”“原味+椰果”“原味+布丁”……每一种排列组合都提前做成单独的成品类！
 */
public class SmsNotifier implements Notifier {
    // 小本本：用来按顺序记下发出了哪些通知
    private final List<String> sentLog;

    public SmsNotifier(List<String> sentLog) {
        this.sentLog = sentLog;
    }

    @Override
    public void send(String message) {
        // 往小本本里记一笔 "SMS:消息内容"，表示成功发出去了一条短信
        sentLog.add("SMS:" + message);
    }
}
