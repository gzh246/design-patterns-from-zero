package com.designpatterns.fromzero.behavioral.p25_memento.after;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 【角色自我介绍：游戏里的“密封存档水晶”】
 * 里面封存着活动配置本体在某一刻的完整存档（页面布局、楼层顺序、满减规则），自带两把保护锁：
 * 1. 全身没有一个 public 方法（包级私有）：历史存档柜和外人只能存盒子、打不开偷看，只有同包里的 ActivityConfig 能亲手封盒和拆盒；
 * 2. 封存时立刻独立复制一份塑封照片，后续再怎么改活动配置本体，也不会把已经存好的历史水晶污染！
 */
public final class ConfigMemento {

    private final String layout;
    private final List<String> floors;
    private final Map<String, String> rules;

    // 刻意不写 public：只允许同包里的活动配置本体（ActivityConfig）拍照封存和拆封读取
    ConfigMemento(String layout, List<String> floors, Map<String, String> rules) {
        this.layout = layout;
        // 拍成独立只读副本，和外面正在改的清单彻底切断联系
        this.floors = List.copyOf(floors);
        this.rules = Map.copyOf(rules);
    }

    String getLayout() {
        return layout;
    }

    List<String> getFloors() {
        return floors;
    }

    Map<String, String> getRules() {
        return new LinkedHashMap<>(rules);
    }
}
