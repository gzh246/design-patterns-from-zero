package com.designpatterns.fromzero.labs.lab04_overengineering.overengineered;

import java.util.EnumMap;
import java.util.Map;

/**
 * 【角色自我介绍】“杀鸡用牛刀”博物馆 · 第 7 间房子：大炮打蚊子的“单例策略大工厂”
 *
 * 吐槽时间：一共就只有 JSON 和 XML 两个永远不变的解析分支，
 * 却为了想象中“万一明年老板想加 YAML 呢”这种根本没发生的事，
 * 一口气叠了【单例模式 + 工厂模式 + 策略注册表】三件重装备！
 * 删掉这整间房子、改回两个朴素 if，代码立刻清爽十倍。
 */
public final class ParserStrategyFactory {

    // 单例模式架势：全程序只造这一座“策略大工厂”
    private static final ParserStrategyFactory INSTANCE = new ParserStrategyFactory();
    // 工厂里的货架：把 JSON 和 XML 两位策略员工摆在对应格子里
    private final Map<ConfigFormat, ConfigParseStrategy> registry = new EnumMap<>(ConfigFormat.class);

    private ParserStrategyFactory() {
        // 工厂开张时把唯二的两位解析员工登记上架
        registry.put(ConfigFormat.JSON, new JsonParseStrategy());
        registry.put(ConfigFormat.XML, new XmlParseStrategy());
    }

    public static ParserStrategyFactory getInstance() {
        // 想领策略员工，得先来这个单例入口领工厂大门钥匙
        return INSTANCE;
    }

    public ConfigParseStrategy getStrategy(ConfigFormat format) {
        // 按格式去货架上找对应的策略员工，找不到就报错
        ConfigParseStrategy strategy = registry.get(format);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported format: " + format);
        }
        return strategy;
    }
}
