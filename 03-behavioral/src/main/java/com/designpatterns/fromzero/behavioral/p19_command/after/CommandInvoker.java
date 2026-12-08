package com.designpatterns.fromzero.behavioral.p19_command.after;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/**
 * 【角色自我介绍】我是收银台上的“小票插签座 + 撤销按钮”（命令调用者）。
 *
 * 生活比喻：每执行完一张点菜小票，我就顺手把它摞在历史小票堆的最顶上！
 * 我压根不用管这张小票改的是价格、库存还是商品标题——只要是标准小票（Command），
 * 我都能帮你稳稳执行，手抖改错了按一下 undoLast() 就能抽出最上面那张一秒擦回原样！
 */
public class CommandInvoker {

    // 历史小票堆：最新执行的小票压在最上面，撤销时先拿最上面的
    private final Deque<Command> history = new ArrayDeque<>();

    /** 接过一张小票去执行，干完活后顺手摞进历史小票堆的最顶上。 */
    public void execute(Command command) {
        // 先检查别把空纸条（null）塞进来执行
        Objects.requireNonNull(command, "command must not be null");
        // 小心机：先执行成功、再放进小票堆！万一这张小票半路出错了，绝不让坏小票混进历史记录里
        command.execute();
        history.push(command);
    }

    /** 按下“橡皮擦撤销键”：从历史小票堆最顶上抽出最近那张小票，执行它的 undo() 擦回原样！ */
    public boolean undoLast() {
        // 如果小票堆已经空空如也、没东西可撤了，就温柔返回 false
        if (history.isEmpty()) {
            return false;
        }
        // pop() 就像从一摞盘子最上面端走最顶上那一张，连续调用就能一步步往回退！
        Command last = history.pop();
        // 触发这张小票背面的橡皮擦，恢复改动之前的原样
        last.undo();
        return true;
    }

    public int historySize() {
        return history.size();
    }
}
