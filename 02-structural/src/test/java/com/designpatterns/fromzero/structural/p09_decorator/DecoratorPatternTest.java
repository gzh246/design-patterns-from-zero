package com.designpatterns.fromzero.structural.p09_decorator;

import com.designpatterns.fromzero.structural.p09_decorator.after.EmailDecorator;
import com.designpatterns.fromzero.structural.p09_decorator.after.Notifier;
import com.designpatterns.fromzero.structural.p09_decorator.after.NotifierDecorator;
import com.designpatterns.fromzero.structural.p09_decorator.after.PushDecorator;
import com.designpatterns.fromzero.structural.p09_decorator.after.SmsNotifier;
import com.designpatterns.fromzero.structural.p09_decorator.before.CombinatoricNotifierSelector;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【故事剧场 · 装饰器模式】奶茶店卖“固定死板套餐” vs “现场自由加料套娃”，高下立判！
 * 下面 3 场戏带你亲眼看懂：旧写法怎么因为“加一种新料”当场爆炸，装饰器怎么像俄罗斯套娃一样任意叠层！
 */
class DecoratorPatternTest {

    /**
     * 【第 1 场戏 · 先演事故】旧奶茶店把所有组合提前写死成子类，新来一种小料直接炸店！
     */
    @Test
    void before_combinatoricSubclassesExplodeAndFailOnUnanticipatedCombination() {
        // 准备记事小本本（记下实际发出的每条通知），请出旧版写死套餐的点单员
        List<String> log = new ArrayList<>();
        CombinatoricNotifierSelector selector = new CombinatoricNotifierSelector(log);

        // 先点一杯提前写死的三合一套餐（短信+邮件+推送）：因为提前手写了这个子类，勉强能端出来
        var triple = selector.select(Set.of("SMS", "EMAIL", "PUSH"));
        triple.send("您的订单已支付成功");
        // 考官核对小本本：3 条通知按固定顺序记了下来
        assertEquals(List.of("SMS:您的订单已支付成功", "EMAIL:您的订单已支付成功", "PUSH:您的订单已支付成功"), log);

        // 悲剧爆发：客人想点“短信 + 钉钉”！老板没提前补写新组合子类，点单员直接抛异常罢工！
        UnsupportedOperationException ex = assertThrows(
                UnsupportedOperationException.class,
                () -> selector.select(Set.of("SMS", "DINGTALK"))
        );
        // 确认报错原因正是“类爆炸”失控
        assertTrue(ex.getMessage().contains("类爆炸"));
    }

    /**
     * 【第 2 场戏 · 拆雷成功】用装饰器像俄罗斯套娃一样现场给奶茶加料，顺序还能随便颠倒！
     */
    @Test
    void after_decoratorsStackDynamicallyInArbitraryOrder() {
        // === 组合 A：原味短信打底 -> 套一层邮件（椰果） -> 最外层再套一层推送（布丁） ===
        List<String> log1 = new ArrayList<>();
        Notifier smsEmailPush = new PushDecorator(
                new EmailDecorator(new SmsNotifier(log1), log1),
                log1
        );

        // 对外只喊一句 send()，调用会先钻到最里层的短信，再逐层往外加料！
        smsEmailPush.send("ORD-1001 已发货");

        // 考官验收小本本：顺序严丝合缝对应由里到外的套娃顺序（先 SMS -> 再 EMAIL -> 最后 PUSH）
        assertEquals(List.of("SMS:ORD-1001 已发货", "EMAIL:ORD-1001 已发货", "PUSH:ORD-1001 已发货"), log1);

        // === 组合 B：客人反悔想“先发推送再发邮件”！把外面两层壳上下对调即可，老类一行不改！ ===
        List<String> log2 = new ArrayList<>();
        Notifier smsPushEmail = new EmailDecorator(
                new PushDecorator(new SmsNotifier(log2), log2),
                log2
        );

        // 再喊一句 send() 发货通知
        smsPushEmail.send("ORD-1002 已发货");
        // 考官验收小本本：顺序立刻翻转为 SMS -> PUSH -> EMAIL，想怎么搭就怎么搭！
        assertEquals(List.of("SMS:ORD-1002 已发货", "PUSH:ORD-1002 已发货", "EMAIL:ORD-1002 已发货"), log2);
    }

    /**
     * 【第 3 场戏 · 加新料不拆店】新增“钉钉”新渠道，只需套一个新壳，老代码纹丝不动！
     */
    @Test
    void after_addingNewChannelDecoratorRequiresZeroEditsToExistingClasses() {
        // 先拿一杯现成的“短信 + 邮件”奶茶作为底子
        List<String> log = new ArrayList<>();
        Notifier base = new EmailDecorator(new SmsNotifier(log), log);

        // 现场继承 NotifierDecorator 造一个全新“钉钉套娃壳”套在最外面，
        // 既不用改 SmsNotifier，也不用动 EmailDecorator 或 PushDecorator！
        Notifier withDingTalk = new NotifierDecorator(base) {
            @Override
            public void send(String message) {
                // 先让里层的短信和邮件都发完
                super.send(message);
                // 再在最外层补发一条钉钉消息
                log.add("DINGTALK:" + message);
            }
        };

        // 对最外层喊一声 send() 发出大额订单告警
        withDingTalk.send("大额订单告警");

        // 考官验收小本本：原有的短信、邮件和刚加的钉钉完美接力，一条不落！
        assertEquals(List.of("SMS:大额订单告警", "EMAIL:大额订单告警", "DINGTALK:大额订单告警"), log);
    }
}
