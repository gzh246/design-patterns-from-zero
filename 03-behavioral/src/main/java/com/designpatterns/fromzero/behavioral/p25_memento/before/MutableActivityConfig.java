package com.designpatterns.fromzero.behavioral.p25_memento.before;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 【角色自我介绍：没有存档水晶的“一改就毁旧版配置”（Before 反例）】
 *
 * 想象你在玩一个不能存档的游戏：辛辛苦苦搭好了一上午的双十一大促页面，
 * 下午运营手一抖把排版改坏了——因为这个类只会“直接拿新数据覆盖旧数据”，
 * 既没有拍照封存的存档水晶，也没有一键时光倒流的读档功能，上午的心血瞬间灰飞烟灭，只能哭着从头重配！
 */
public class MutableActivityConfig {

    /** 当前页面布局（一旦改写，原来的值就永远找不回来了）。 */
    private String layout;
    /** 当前展示楼层列表（每次修改都会直接 clear 清空覆写）。 */
    private final List<String> floors = new ArrayList<>();
    /** 当前优惠规则表（同名键一覆盖，旧规则立刻消失）。 */
    private final Map<String, String> rules = new LinkedHashMap<>();

    public MutableActivityConfig(String layout, List<String> floors, Map<String, String> rules) {
        this.layout = layout;
        this.floors.addAll(floors);
        this.rules.putAll(rules);
    }

    /**
     * 翻车点：直接原地覆写布局和楼层，改之前不留任何历史存档，想后悔都没门！
     */
    public void updateLayoutAndFloors(String newLayout, List<String> newFloors) {
        this.layout = newLayout;
        this.floors.clear();
        this.floors.addAll(newFloors);
    }

    /** 直接原地覆盖规则，旧的优惠规则瞬间被抹掉。 */
    public void putRule(String key, String value) {
        this.rules.put(key, value);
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

    /**
     * 坦白交代：这个旧版配置压根不支持回滚读档（永远返回 false）。
     */
    public boolean supportsRollback() {
        return false;
    }
}
