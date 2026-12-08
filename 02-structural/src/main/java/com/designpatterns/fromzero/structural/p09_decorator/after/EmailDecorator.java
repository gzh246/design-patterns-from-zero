package com.designpatterns.fromzero.structural.p09_decorator.after;

import java.util.List;
import java.util.Objects;

/**
 * 【角色自我介绍 · 装饰器重构版】嗨，我是奶茶店里的“椰果加料层”——邮件通知装饰器！
 * 我自己不单卖，专门负责往任何一杯现成的 Notifier 外面再套一层“发邮件”功能：
 * 不管我肚子里包的是纯短信，还是已经加了推送的奶茶，我套上去照样严丝合缝！
 */
public class EmailDecorator extends NotifierDecorator {
    // 用来记录发送轨迹的小本本
    private final List<String> sentLog;

    // 把上一层娃娃（wrapped）交给父类兜住，再把自己用的小本本收好并防空检查
    public EmailDecorator(Notifier wrapped, List<String> sentLog) {
        super(wrapped);
        this.sentLog = Objects.requireNonNull(sentLog, "sentLog must not be null");
    }

    @Override
    public void send(String message) {
        // 第 1 步：先喊父类叫醒肚子里的内层娃娃（比如短信或推送），让里面把活先干完
        super.send(message);
        // 第 2 步：轮到我这一层“加料”——补发一封邮件！
        // 小贴士：如果你希望“先发邮件再走内层”，只要把上面这行和下面这行上下对调就搞定！
        sentLog.add("EMAIL:" + message);
    }
}
