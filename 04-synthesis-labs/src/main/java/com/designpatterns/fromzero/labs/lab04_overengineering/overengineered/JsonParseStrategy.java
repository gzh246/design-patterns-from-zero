package com.designpatterns.fromzero.labs.lab04_overengineering.overengineered;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【角色自我介绍】“杀鸡用牛刀”博物馆 · 第 3 间房子：专门拆 JSON 的小房间（具体策略 1）
 *
 * 仔细瞧瞧里面的代码：跟隔壁 SimpleConfigParser 里那个 7 行小 if 几乎一字不差！
 * 为了凑齐“策略模式”的架子，硬把这 7 行代码单独搬出来盖了一间房。
 */
public class JsonParseStrategy implements ConfigParseStrategy {
    @Override
    public Map<String, String> parse(String content) {
        // 按原文顺序装拆出来的“名字 -> 内容”
        Map<String, String> result = new LinkedHashMap<>();
        // 剥掉最外层的 "{" 和 "}" 大括号
        String body = content.trim().replaceAll("^\\{|}$", "");
        // 按逗号拆成一对一对，再按冒号拆成名字和内容，去掉两头双引号放进字典
        for (String pair : body.split(",")) {
            String[] kv = pair.split(":", 2);
            if (kv.length == 2) {
                result.put(kv[0].trim().replaceAll("^\"|\"$", ""),
                        kv[1].trim().replaceAll("^\"|\"$", ""));
            }
        }
        return result;
    }
}
