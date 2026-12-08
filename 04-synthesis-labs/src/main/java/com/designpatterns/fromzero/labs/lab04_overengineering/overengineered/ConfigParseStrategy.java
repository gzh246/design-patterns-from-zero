package com.designpatterns.fromzero.labs.lab04_overengineering.overengineered;

import java.util.Map;

/**
 * 【角色自我介绍】“杀鸡用牛刀”博物馆 · 第 2 间房子：解析方案统一牌子（策略接口）
 *
 * 为什么要吐槽它是过度设计？
 * 因为老板早就说过“永远只有 JSON 和 XML 两种格式”，不会天天冒出第 3、4、5 种新格式；
 * 硬抽一个策略接口，除了让看代码的人多点开一个文件、多跳一次弯，没带来任何好处！
 */
public interface ConfigParseStrategy {

    // 把一段配置文本拆成“名字 -> 内容”的小字典
    Map<String, String> parse(String content);
}
