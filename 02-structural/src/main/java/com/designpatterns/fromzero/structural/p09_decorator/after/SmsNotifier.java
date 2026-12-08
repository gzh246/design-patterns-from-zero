package com.designpatterns.fromzero.structural.p09_decorator.after;

import java.util.List;
import java.util.Objects;

/**
 * 【角色自我介绍 · 装饰器重构版】嗨，我是最里层那杯“打底的原味奶茶”（具体核心组件）！
 * 就像俄罗斯套娃最里面那个实心小娃娃，我肚子里不再包着别的通知器了——
 * 当外面一层层装饰器把电话接力打到我这里时，我负责把最基础的短信发出去，套娃到此见底！
 */
public class SmsNotifier implements Notifier {
    // 记事小本本，用来按顺序记录每一层发出的通知
    private final List<String> sentLog;

    // 构造时顺手检查一下：小本本绝不能是空的（null），否则发短信时记不了账会崩溃
    public SmsNotifier(List<String> sentLog) {
        this.sentLog = Objects.requireNonNull(sentLog, "sentLog must not be null");
    }

    @Override
    public void send(String message) {
        // 实心小娃娃只专注干自己这一件事：发短信！以后发短信规则变了，全项目只改我这一行
        sentLog.add("SMS:" + message);
    }
}
