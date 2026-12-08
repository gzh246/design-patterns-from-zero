package com.designpatterns.fromzero.behavioral.p25_memento.after;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 【角色自我介绍：会自己存档和读档的“活动配置本体”】
 * 就像闯关游戏里的主角，身上带着当前页面布局、展示楼层、优惠规则和一枚内部防伪指纹。
 * 大改前按 save() 把当前样子封进“存档水晶”交给历史存档柜；改坏后拿回水晶调 restore(ConfigMemento)，立刻自己恢复旧版本！
 */
public class ActivityConfig {

    private String layout;
    private final List<String> floors = new ArrayList<>();
    private final Map<String, String> rules = new LinkedHashMap<>();
    // 活动配置本体私有的内部防伪码，每次改动或读档恢复后都会自动重算
    private String internalChecksum = "INIT";

    public ActivityConfig(String layout, List<String> floors, Map<String, String> rules) {
        this.layout = Objects.requireNonNull(layout);
        this.floors.addAll(floors);
        this.rules.putAll(rules);
        recomputeChecksum();
    }

    /**
     * 运营修改页面排版和楼层顺序（改完后自动更新防伪码）。
     */
    public void updateLayoutAndFloors(String newLayout, List<String> newFloors) {
        this.layout = Objects.requireNonNull(newLayout);
        // 先清空旧楼层列表，再把新楼层按顺序装进去
        this.floors.clear();
        this.floors.addAll(newFloors);
        recomputeChecksum();
    }

    /**
     * 运营新增或修改一条优惠规则（改完后自动更新防伪码）。
     */
    public void putRule(String key, String value) {
        this.rules.put(key, value);
        recomputeChecksum();
    }

    /**
     * 【按存档键！活动配置本体自己把当前状态拍进一颗“密封存档水晶”】
     * 外面和历史存档柜完全不用管我里面有几个字段，全由我自己亲手封进 ConfigMemento 盒子递出去！
     */
    public ConfigMemento save() {
        return new ConfigMemento(layout, floors, rules);
    }

    /**
     * 【按读档键！活动配置本体接过存档水晶，自己拆封并整体恢复到当年状态】
     * 因为我和 ConfigMemento 住在同一个包里，只有我能打开水晶里的包级私有方法，
     * 一口气把布局、楼层、规则全换回当年的样子，再顺手重算内部防伪码！
     */
    public void restore(ConfigMemento memento) {
        Objects.requireNonNull(memento, "memento must not be null");
        this.layout = memento.getLayout();
        this.floors.clear();
        this.floors.addAll(memento.getFloors());
        this.rules.clear();
        this.rules.putAll(memento.getRules());
        recomputeChecksum();
    }

    private void recomputeChecksum() {
        this.internalChecksum = layout + "#" + floors.size() + "#" + rules.size();
    }

    public String getLayout() {
        return layout;
    }

    public List<String> getFloors() {
        return List.copyOf(floors);
    }

    public Map<String, String> getRules() {
        return Map.copyOf(rules);
    }

    public String getInternalChecksum() {
        return internalChecksum;
    }
}
