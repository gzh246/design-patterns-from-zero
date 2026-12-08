package com.designpatterns.fromzero.labs.lab03_constraint_architectures.chain;

import com.designpatterns.fromzero.labs.lab03_constraint_architectures.PostPayTaskState;

import java.util.ArrayList;
import java.util.List;

/**
 * 【角色自我介绍】排成一队的“机场安检门”（架构 2：责任链模式）
 *
 * 适用规矩（约束 2）：必须排着队一关一关过，只要前面哪一关亮了红灯，立刻原地刹车，后面的全部取消！
 *
 * 对比上面的“大喇叭观察者”：
 * - 大喇叭观察者：大家一起冲，一个人摔倒不管别人；
 * - 安检门责任链：第一道门（查库存）要是亮红灯“货不够”，后面的发通知、加积分、记账门全都不开！
 */
public abstract class PostPayHandler {

    // 紧挨着自己身后的“下一道安检门”（如果是最后一道门，这里就是 null）
    private PostPayHandler next;

    /**
     * 把下一道安检门接在自己屁股后面，并返回下一道门本身，
     * 这样就能像接小火车车厢一样一气呵成连起来：
     * stock.linkWith(notify).linkWith(points).linkWith(audit)
     */
    public PostPayHandler linkWith(PostPayHandler next) {
        this.next = next;
        return next;
    }

    /**
     * 从当前这道门开始过安检，最后交回一份“闯关结果报告”（有没有全过、卡在哪一关、过了哪些关）。
     */
    public final ChainOutcome handle(PostPayTaskState state) {
        // 准备一张空白打卡表，每过一关就在上面打一个勾
        List<String> executed = new ArrayList<>();
        return executeFromHere(state, executed);
    }

    private ChainOutcome executeFromHere(PostPayTaskState state, List<String> executed) {
        // 先让当前这道安检门检查：返回 null 表示绿灯放行，返回文字说明表示红灯拦下
        String failureReason = doHandle(state);
        if (failureReason != null) {
            // 关键点（一亮红灯全线刹车）：直接拿着拦下原因回家，绝不喊 next 下一道门开门！
            return new ChainOutcome(false, failureReason, List.copyOf(executed));
        }
        // 本关绿灯通过！在打卡表上写下自己的关卡名
        executed.add(stepName());
        // 如果我已经是最后一道安检门了，恭喜全部通关，交回成功报告！
        if (next == null) {
            return new ChainOutcome(true, null, List.copyOf(executed));
        }
        // 后面还有门，就把大账本和打卡表原样递给下一道安检门继续检查
        return next.executeFromHere(state, executed);
    }

    // 报出这道安检门的名字（比如 STOCK、NOTIFICATION）
    protected abstract String stepName();

    /**
     * 这道安检门具体的检查规则：
     * @return 返回 null 表示绿灯放行；返回一段原因文字表示亮红灯拦下、立刻终止整条链
     */
    protected abstract String doHandle(PostPayTaskState state);

    /**
     * 过完安检后的成绩单：是否全部通过（completed）、卡在哪个红灯原因（abortedReason）、通过了哪些关（executedSteps）。
     */
    public record ChainOutcome(boolean completed, String abortedReason, List<String> executedSteps) {
    }
}
