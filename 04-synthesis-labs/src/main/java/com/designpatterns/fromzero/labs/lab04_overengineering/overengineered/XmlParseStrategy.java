package com.designpatterns.fromzero.labs.lab04_overengineering.overengineered;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【角色自我介绍】“杀鸡用牛刀”博物馆 · 第 4 间房子：专门拆 XML 的小房间（具体策略 2）
 *
 * 跟第 3 间房子一样，里面的逻辑和隔壁 SimpleConfigParser 里的 XML 分支完全相同，
 * 仅仅为了摆出“我有策略模式”的造型，又多盖了一间空荡荡的新房子。
 */
public class XmlParseStrategy implements ConfigParseStrategy {
    @Override
    public Map<String, String> parse(String content) {
        // 按原文顺序装拆出来的“标签名 -> 标签值”
        Map<String, String> result = new LinkedHashMap<>();
        // 一行一行往下读
        for (String line : content.split("\\R")) {
            String trimmed = line.trim();
            // 找到类似 <timeout>3000</timeout> 这种有头有尾的标签行
            if (trimmed.startsWith("<") && !trimmed.startsWith("</")) {
                int gt = trimmed.indexOf('>');
                int endTag = trimmed.indexOf("</", gt + 1);
                // 确认不是外层 <config> 壳子后，把中间夹着的键和值抠出来放进字典
                if (gt > 1 && endTag > gt) {
                    result.put(trimmed.substring(1, gt).trim(), trimmed.substring(gt + 1, endTag).trim());
                }
            }
        }
        return result;
    }
}
