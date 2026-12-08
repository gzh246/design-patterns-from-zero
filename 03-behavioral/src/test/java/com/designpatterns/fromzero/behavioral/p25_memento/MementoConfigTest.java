package com.designpatterns.fromzero.behavioral.p25_memento;

import com.designpatterns.fromzero.behavioral.p25_memento.after.ActivityConfig;
import com.designpatterns.fromzero.behavioral.p25_memento.after.ConfigHistory;
import com.designpatterns.fromzero.behavioral.p25_memento.after.ConfigMemento;
import com.designpatterns.fromzero.behavioral.p25_memento.before.MutableActivityConfig;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【角色自我介绍：备忘录模式（游戏存档水晶）的“考官测试间”】
 *
 * 这个测试类会演两场“大促改版手滑事故”：
 * 1. 第 1 场（Before 反例）：没存档水晶，改坏页面后旧版本直接人间蒸发，完全没法回退；
 * 2. 第 2 场（After 正例）：每次改版前都存一颗密封水晶进历史存档柜，手滑改坏成 v3 后连读两次档，
 *       稳稳退回 v2、再退回 v1，并验证水晶对外暴露的 public 方法数为 0、绝不泄密！
 */
class MementoConfigTest {

    /**
     * 实验 1（没有存档水晶的悲剧）：原地覆写直接毁掉上午辛辛苦苦配好的页面。
     */
    @Test
    void before_overwritingConfigDestroysPriorLayoutWithoutRollback() {
        // ① 准备场景：上午辛辛苦苦搭好三列网格（GRID_3COL）大促页面和满 200 减 30 规则
        MutableActivityConfig config = new MutableActivityConfig(
                "GRID_3COL",
                List.of("秒杀会场", "爆款榜单", "满减专区"),
                Map.of("fullReduction", "200-30")
        );

        // ② 触发操作：下午临时手滑把排版改成了坏掉的单列布局，规则也顺手覆写错
        config.updateLayoutAndFloors("BROKEN_SINGLE_COL", List.of("测试楼层"));
        config.putRule("fullReduction", "500-10");

        // ③ 断言验证（悲剧实锤！）：上午配好的三列网格彻底被毁掉，而且不支持回滚（supportsRollback 为 false）
        assertEquals("BROKEN_SINGLE_COL", config.getLayout());
        assertEquals(List.of("测试楼层"), config.getFloors());
        assertFalse(config.supportsRollback());
    }

    /**
     * 实验 2（有了存档水晶和存档柜）：连续多步时光倒流，并且严守隐私红线（零 public 方法）。
     */
    @Test
    void after_historyAndMementoRestoreSnapshotWithoutBreakingEncapsulation() {
        // ① 准备场景：主角配好上午的 v1 版本，马上按 save() 封进第 1 颗存档水晶交给存档柜保管
        ActivityConfig config = new ActivityConfig(
                "GRID_3COL",
                List.of("秒杀会场", "爆款榜单", "满减专区"),
                Map.of("fullReduction", "200-30")
        );
        ConfigHistory history = new ConfigHistory();
        history.push(config.save());

        // ② 触发操作（演进到 v2 并再存第 2 颗水晶）：换顶部横幅排版、加了 VIP 九折规则，存好档
        config.updateLayoutAndFloors("BANNER_TOP", List.of("爆款榜单", "秒杀会场"));
        config.putRule("vipDiscount", "0.9");
        history.push(config.save());

        //    接着手滑把页面改坏成彻底空白的 v3，规则也被改成了无效值 INVALID
        config.updateLayoutAndFloors("BROKEN_EMPTY", List.of());
        config.putRule("fullReduction", "INVALID");
        assertEquals("BROKEN_EMPTY", config.getLayout());

        // ③ 第 1 次时光倒流（读档回 v2）：从存档柜最顶层拿出第 2 颗水晶，交还给主角自己拆封恢复！
        config.restore(history.pop());
        assertEquals("BANNER_TOP", config.getLayout());
        assertEquals(List.of("爆款榜单", "秒杀会场"), config.getFloors());
        assertEquals(Map.of("fullReduction", "200-30", "vipDiscount", "0.9"), config.getRules());

        // ④ 第 2 次时光倒流（继续读档回上午的 v1）：拿出第 1 颗水晶恢复，此时柜子空了，再硬读档就会报错
        config.restore(history.pop());
        assertEquals("GRID_3COL", config.getLayout());
        assertEquals(List.of("秒杀会场", "爆款榜单", "满减专区"), config.getFloors());
        assertEquals(Map.of("fullReduction", "200-30"), config.getRules());
        assertTrue(history.isEmpty());
        assertThrows(IllegalStateException.class, history::pop);

        // ⑤ 【辅助代码，先不用细看】隐私防线检查：统计 ConfigMemento 对外暴露的 public 方法数必须为 0，
        //    证明历史存档柜和外人都打不开这颗密封水晶！
        long publicAccessorCount = Arrays.stream(ConfigMemento.class.getDeclaredMethods())
                .filter(m -> Modifier.isPublic(m.getModifiers()))
                .count();
        assertEquals(0L, publicAccessorCount);
    }
}
