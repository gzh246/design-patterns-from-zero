package com.designpatterns.fromzero.labs.lab04_overengineering.simple;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【角色自我介绍】正面榜样：一间干干净净的“小木屋”（朴素简洁版，~30 行核心代码）
 *
 * 要干的活其实超级简单：把一小段 JSON 或 XML 文本，拆成“名字 → 内容”的对照表（Map），
 * 而且明明白白只有这两种格式，以后也不会天天加新格式。
 *
 * 对比隔壁 overengineered/ 包里硬生生盖出来的 9 间房子：
 * 这间小木屋干完的结果跟那 9 间房子一模一样，但你从上往下读一遍，
 * 30 秒就能看懂每一行在干嘛，根本不用绕五道弯！记住一句话：够用就好，别杀鸡用牛刀！
 */
public class SimpleConfigParser {

    /**
     * 把一段配置文字（JSON 或 XML）拆成“键 → 值”的小字典。
     */
    public Map<String, String> parse(String format, String content) {
        // 第 1 步（门口查空）：没告诉我格式，或者内容是空的，直接礼貌提醒报错
        if (format == null || content == null || content.isBlank()) {
            throw new IllegalArgumentException("format and content must not be blank");
        }
        // 用 LinkedHashMap 记下结果，好处是拆出来的顺序和原文一模一样，不乱跑
        Map<String, String> result = new LinkedHashMap<>();
        // 把格式名去掉两边空格、全转成大写（这样传 "json" 和 "JSON" 都能认出来）
        String normalized = format.trim().toUpperCase();

        // 分支 1：如果是 JSON 格式（长这样：{"timeout":"3000","retry":"2"}）——直接几行搞定，不乱抽策略工厂！
        if ("JSON".equals(normalized)) {
            // 先把最外面的左大括号 "{" 和右大括号 "}" 剥掉
            String body = content.trim().replaceAll("^\\{|}$", "");
            // 按逗号切开，每一段都是一对 "key":"value"
            for (String pair : body.split(",")) {
                // 按第一个冒号切成两半：kv[0] 是名字，kv[1] 是内容
                String[] kv = pair.split(":", 2);
                if (kv.length == 2) {
                    // 把两边讨厌的双引号去掉，放进结果字典里
                    result.put(unquote(kv[0]), unquote(kv[1]));
                }
            }
            return result;
        }

        // 分支 2：如果是 XML 格式（长这样：<timeout>3000</timeout>）——同样直截了当写明白！
        if ("XML".equals(normalized)) {
            // 按换行符一行一行拆开来看
            for (String line : content.split("\\R")) {
                String trimmed = line.trim();
                // 只挑以 "<" 开头、但不是 "</" 结束标签的那种行（比如 <timeout>3000</timeout>）
                if (trimmed.startsWith("<") && !trimmed.startsWith("</")) {
                    // 找到第一个 ">" 的位置，它前面就是标签名（key）
                    int gt = trimmed.indexOf('>');
                    // 再往后找 "</" 的位置，">" 和 "</" 之间夹着的就是内容（val）
                    int endTag = trimmed.indexOf("</", gt + 1);
                    // 确认这一行既有头标签又有尾标签（跳过像 <config> 这种外壳行）
                    if (gt > 1 && endTag > gt) {
                        String key = trimmed.substring(1, gt).trim();
                        String val = trimmed.substring(gt + 1, endTag).trim();
                        result.put(key, val);
                    }
                }
            }
            return result;
        }
        // 要是既不是 JSON 也不是 XML，说明不认识这种格式，直接报错
        throw new IllegalArgumentException("Unsupported format: " + format);
    }

    // 小帮手方法：把字符串最开头和最末尾的双引号（"）剥掉
    private String unquote(String s) {
        return s.trim().replaceAll("^\"|\"$", "");
    }
}
