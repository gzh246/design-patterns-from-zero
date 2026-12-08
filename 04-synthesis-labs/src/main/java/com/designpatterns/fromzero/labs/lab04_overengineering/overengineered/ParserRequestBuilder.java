package com.designpatterns.fromzero.labs.lab04_overengineering.overengineered;

/**
 * 【角色自我介绍】“杀鸡用牛刀”博物馆 · 第 6 间房子：填 3 格信封的专职“建造者”（过度设计样本）
 *
 * 什么时候才真的需要建造者（Builder）？像拼豪华乐高城堡那样有 8 个、10 个可选零件，容易传串顺序的时候！
 * 这里一共就 3 个小参数，本来一行 new 或直接传给方法就搞定了，硬造一个建造者类纯属“脚手架比房子大”。
 */
public final class ParserRequestBuilder {
    // 临时暂存要放进信封的第 1 格：配置格式
    private ConfigFormat format;
    // 临时暂存要放进信封的第 2 格：配置原文
    private String content;
    // 临时暂存要放进信封的第 3 格：审计开关
    private boolean auditEnabled;

    public ParserRequestBuilder format(ConfigFormat format) {
        // 填第 1 格，并返回自己方便后面连着打点调用
        this.format = format;
        return this;
    }

    public ParserRequestBuilder content(String content) {
        // 填第 2 格，继续返回自己
        this.content = content;
        return this;
    }

    public ParserRequestBuilder auditEnabled(boolean auditEnabled) {
        // 填第 3 格，继续返回自己
        this.auditEnabled = auditEnabled;
        return this;
    }

    public ParserRequest build() {
        // 封口前检查格式和原文是不是空的（隔壁 SimpleConfigParser 一行 if 就顺手查完了）
        if (format == null || content == null || content.isBlank()) {
            throw new IllegalArgumentException("format and content must not be blank");
        }
        // 大费周章点完一串方法，终于造出了那个只有 3 个字段的小信封！
        return new ParserRequest(format, content, auditEnabled);
    }
}
