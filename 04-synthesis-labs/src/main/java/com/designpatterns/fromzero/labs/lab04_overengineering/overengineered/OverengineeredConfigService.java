package com.designpatterns.fromzero.labs.lab04_overengineering.overengineered;

import java.util.Map;

/**
 * 【角色自我介绍】“杀鸡用牛刀”博物馆 · 第 9 间房子：绕五道弯的“总接待大厅”（过度设计反例总入口）
 *
 * 欢迎参观经典反面教材！本来隔壁 simple.SimpleConfigParser 30 行、1 个文件就能干完的小活，
 * 在这里为了炫技“把学过的设计模式全用上”，硬生生盖了整整 9 间房子（策略 + 工厂 + 单例 + 建造者 + 装饰器）！
 *
 * 请跟着下面 5 步亲眼数一数，干这么点小活竟然要绕多少道弯：
 * 第 1 弯枚举 → 第 2 弯建造者装信封 → 第 3 弯找单例大工厂领策略 → 第 4 弯套一件没人看的装饰器外套 → 第 5 弯才终于开始干活！
 */
public class OverengineeredConfigService {

    public Map<String, String> parseConfig(String format, String content) {
        // 绕第 1 弯：先把字符串转成专门造出来的 ConfigFormat 枚举牌子
        ConfigFormat parsedFormat = ConfigFormat.valueOf(format.trim().toUpperCase());
        // 绕第 2 弯（过度设计之建造者）：就 3 个参数，偏要请 Builder 一步步填进 ParserRequest 豪华信封
        ParserRequest request = new ParserRequestBuilder()
                .format(parsedFormat)
                .content(content)
                .auditEnabled(true)
                .build();
        // 绕第 3 弯（过度设计之单例+工厂+策略）：总共就 2 种固定格式，偏要去单例大工厂里领一位策略员工
        ConfigParseStrategy strategy = ParserStrategyFactory.getInstance().getStrategy(request.getFormat());
        // 绕第 4 弯（过度设计之装饰器）：全系统就这一件外套，套上去记完字数连返回值都没把日志带出去，直接扔了！
        ConfigParseStrategy decorated = new AuditParserDecorator(strategy, request.isAuditEnabled());
        // 绕第 5 弯：折腾了 9 个类，最后才终于拆出和 SimpleConfigParser 一模一样的 Map！
        return decorated.parse(request.getContent());
    }
}
