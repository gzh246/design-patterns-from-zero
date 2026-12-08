package com.designpatterns.fromzero.behavioral.p29_interpreter.after;

import java.util.Map;
import java.util.Objects;

/**
 * 【角色自我介绍：装着顾客数据的“小资料卡”】
 * 规则树只记住规则（比如“年龄要大于 18”），把具体顾客的年龄、VIP、消费额写进这张只读资料卡递进去，树叶们就能按名字来查！
 */
public class RuleContext {

    private final Map<String, Object> attributes;

    public RuleContext(Map<String, Object> attributes) {
        // 复制成只读资料卡，防止计算中途被外人涂改
        this.attributes = Map.copyOf(Objects.requireNonNull(attributes, "attributes must not be null"));
    }

    /** 按名字查顾客的某一项信息，缺字段时立刻明确报错。 */
    public Object get(String field) {
        if (!attributes.containsKey(field)) {
            throw new IllegalArgumentException("Missing field in RuleContext: " + field);
        }
        return attributes.get(field);
    }
}
