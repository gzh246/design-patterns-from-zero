package com.designpatterns.fromzero.labs.lab04_overengineering.overengineered;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 【角色自我介绍】“杀鸡用牛刀”博物馆 · 第 8 间房子：孤零零的“记字数外套”（装饰器反例）
 *
 * 还记得 Lab 02 什么时候才该用装饰器吗？当你有短信、保价、礼盒好几件外套、而且要自由叠穿换顺序的时候！
 * 可你看看这里：全系统从头到尾只有这孤零零 1 件外套，更搞笑的是——
 * 在第 9 间房子里它被临时套上去记了一行字数，刚解析完连外套带小本本一起被垃圾回收扔掉了，根本没人看过！
 */
public class AuditParserDecorator implements ConfigParseStrategy {

    // 外套里面裹着的那位真正干解析活的策略员工
    private final ConfigParseStrategy delegate;
    // 要不要在小本本上记一下原文有多长
    private final boolean enabled;
    // 记字数的小本本（在总入口 OverengineeredConfigService 里刚写完就被丢弃，成了纯摆设）
    private final List<String> trace = new ArrayList<>();

    public AuditParserDecorator(ConfigParseStrategy delegate, boolean enabled) {
        // 把里层的解析策略和开关装进外套里
        this.delegate = delegate;
        this.enabled = enabled;
    }

    @Override
    public Map<String, String> parse(String content) {
        // 如果开关开着，就煞有介事地记下“本次解析了几个字符”
        if (enabled) {
            trace.add("PARSE_LENGTH=" + content.length());
        }
        // 然后还是把活原封不动交给里层的策略员工去干
        return delegate.parse(content);
    }

    public List<String> getTrace() {
        return List.copyOf(trace);
    }
}
