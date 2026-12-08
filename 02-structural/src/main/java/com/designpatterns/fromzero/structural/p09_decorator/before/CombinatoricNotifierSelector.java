package com.designpatterns.fromzero.structural.p09_decorator.before;

import java.util.List;
import java.util.Set;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是那个快被菜单逼疯的“奶茶点单员”！
 * 客人在手机上随便勾选了几种通知渠道，我本来应该现场舀几勺小料加进去就行；
 * 可是因为后厨全是写死的固定套餐类，我只能拿着一长串 if-else 挨个对暗号，
 * 只要客人点了一个老板没提前做好的组合（比如加个钉钉），我就当场瘫痪罢工！
 */
public class CombinatoricNotifierSelector {
    private final List<String> sentLog;

    public CombinatoricNotifierSelector(List<String> sentLog) {
        this.sentLog = sentLog;
    }

    public Notifier select(Set<String> channels) {
        // 事故现场：只能靠一排排 if 去穷举提前写死的所有组合；新来 1 种渠道，这里和子类数量立刻翻倍！
        if (channels.equals(Set.of("SMS"))) {
            return new SmsNotifier(sentLog);
        }
        if (channels.equals(Set.of("SMS", "EMAIL"))) {
            return new SmsAndEmailNotifier(sentLog);
        }
        if (channels.equals(Set.of("SMS", "PUSH"))) {
            return new SmsAndPushNotifier(sentLog);
        }
        if (channels.equals(Set.of("EMAIL", "PUSH"))) {
            return new EmailAndPushNotifier(sentLog);
        }
        if (channels.equals(Set.of("SMS", "EMAIL", "PUSH"))) {
            return new SmsAndEmailAndPushNotifier(sentLog);
        }
        // 只要客人想要“短信+钉钉”等没提前写死的组合，直接当场举白旗报错！
        throw new UnsupportedOperationException(
                "未编写该通知组合的硬编码子类，类爆炸失控: " + channels);
    }
}
