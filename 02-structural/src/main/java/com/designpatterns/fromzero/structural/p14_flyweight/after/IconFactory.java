package com.designpatterns.fromzero.structural.p14_flyweight.after;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 【角色自我介绍 · 享元模式公共储物柜】嗨，我是地图图标的“公共储物柜管理员”！
 * 无论地图上有 10,000 个还是 100,000 个订单，只要都是那 5 种图标，全来我这排储物柜借同一份就行！
 * 和“单例（全天下只有 1 个）”的区别在于：我柜子里按图标名放着 5 个格子，要同款的人共用同一个格子里的那 1 份。
 */
public final class IconFactory {
    // 【辅助代码，先不用细看】公共储物柜（线程安全），保证同一种图标只会稳稳造出 1 份
    private static final Map<String, MarkerIcon> CACHE = new ConcurrentHashMap<>();

    private IconFactory() {
    }

    // 借图标窗口：报出图标名，柜子里有现成的直接复用，没有才现画 1 份放进去
    public static MarkerIcon getIcon(String type) {
        Objects.requireNonNull(type, "type must not be null");
        if (type.isBlank()) {
            throw new IllegalArgumentException("type must not be blank");
        }
        return CACHE.computeIfAbsent(type, MarkerIcon::new);
    }

    public static int cachedTypeCount() {
        return CACHE.size();
    }
}
