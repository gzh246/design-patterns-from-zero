package com.designpatterns.fromzero.behavioral.p25_memento.after;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/**
 * 【角色自我介绍：只管存盒子、绝不偷看的“历史存档柜”】
 * 活动配置本体每次存一个新档（push），我就把新水晶压在最上面；
 * 改坏了喊读档（pop），我就把最上面那颗最近的水晶原封不动递回给它！
 * 我根本打不开水晶盒子，也不管里面存了什么——活动配置本体管“拍照和恢复”，我只管按顺序保管。
 */
public class ConfigHistory {

    // 存放存档水晶的叠叠乐：最新存的压在最上面，读档时先拿最上面的
    private final Deque<ConfigMemento> snapshots = new ArrayDeque<>();

    /** 收下一颗新的存档水晶，压到历史存档柜最上面。 */
    public void push(ConfigMemento memento) {
        snapshots.push(Objects.requireNonNull(memento, "memento must not be null"));
    }

    /** 从历史存档柜最上面取出最近存的一颗水晶，原封不动交还给活动配置本体自己读档。 */
    public ConfigMemento pop() {
        if (snapshots.isEmpty()) {
            throw new IllegalStateException("No saved config snapshot available to restore");
        }
        return snapshots.pop();
    }

    public boolean isEmpty() {
        return snapshots.isEmpty();
    }

    public int size() {
        return snapshots.size();
    }
}
