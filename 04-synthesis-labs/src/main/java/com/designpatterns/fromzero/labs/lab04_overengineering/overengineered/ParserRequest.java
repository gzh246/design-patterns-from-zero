package com.designpatterns.fromzero.labs.lab04_overengineering.overengineered;

/**
 * 【辅助道具，先不用细看】“杀鸡用牛刀”博物馆 · 第 5 间房子：只装 3 个词的豪华信封（请求对象）
 *
 * 吐槽时间：本来方法括号里直接传 (format, content) 两个参数就完事了，
 * 这里非要先把区区 3 个小字段装进一个专属豪华信封，还得请隔壁第 6 间房子的“建造者”帮着填信封！
 */
public final class ParserRequest {
    // 要解析的是 JSON 还是 XML
    private final ConfigFormat format;
    // 待解析的原始配置文字
    private final String content;
    // 要不要顺便记一条字数日志（其实总入口每次都写死 true，还没人看！）
    private final boolean auditEnabled;

    // 刻意藏成同包可见，逼着大家必须去走第 6 间房子的 Builder 来造信封
    ParserRequest(ConfigFormat format, String content, boolean auditEnabled) {
        this.format = format;
        this.content = content;
        this.auditEnabled = auditEnabled;
    }

    public ConfigFormat getFormat() {
        return format;
    }

    public String getContent() {
        return content;
    }

    public boolean isAuditEnabled() {
        return auditEnabled;
    }
}
