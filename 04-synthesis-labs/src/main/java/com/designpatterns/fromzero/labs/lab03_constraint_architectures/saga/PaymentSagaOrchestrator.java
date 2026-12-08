package com.designpatterns.fromzero.labs.lab03_constraint_architectures.saga;

import com.designpatterns.fromzero.labs.lab03_constraint_architectures.PostPayTaskState;

import java.util.ArrayList;
import java.util.List;

/**
 * 【角色自我介绍】会“倒放多米诺骨牌”的总指挥官（架构 4：出错就倒着撤回）
 *
 * 这套“按顺序执行、哪步出错就倒着一步步退回去”的做法，业界常叫 Saga 编排。
 *
 * 适用规矩（约束 4）：要么 4 件事全部成功，要么只要半路有一件事炸了，就从最后干完的那步倒着退回去，像什么都没发生过！
 *
 * 想象搭好的 4 块多米诺骨牌（1 扣库存 → 2 加积分 → 3 发通知 → 4 记账）：
 * 前三块已经稳稳干完了，结果第 4 块“记账”突然炸了！
 * 如果只像责任链那样原地停下，货也扣了、分也加了、短信也发了，账本却乱套了；
 * 所以总指挥官立刻按“倒放键”：从最后干完的第 3 块开始倒着一步步撤回：
 * 补发回退通知 → 扣回积分 → 退回库存，让一切回到出发前的干净模样！
 */
public class PaymentSagaOrchestrator {

    // 按先后顺序排好队的一排多米诺骨牌（每一块都自带“往前干 + 往后退”两招）
    private final List<SagaStep> steps;

    public PaymentSagaOrchestrator(List<SagaStep> steps) {
        // 把这排骨牌抄成一份不能乱改的固定清单
        this.steps = List.copyOf(steps);
    }

    /**
     * 摆好默认的 4 块多米诺骨牌：1 扣库存 → 2 加积分 → 3 发通知 → 4 记审计账。
     */
    public static PaymentSagaOrchestrator defaultPostPaySaga() {
        return new PaymentSagaOrchestrator(List.of(
                // 第 1 块骨牌：库存（往前 = 扣库存；往后退 = 把货放回货架）
                new SagaStep() {
                    @Override
                    public String name() {
                        return "STOCK";
                    }

                    @Override
                    public void execute(PostPayTaskState state) {
                        // 试着扣走商品，货不够就当场抛异常喊停
                        if (!state.tryDeductStock()) {
                            throw new IllegalStateException("库存不足");
                        }
                    }

                    @Override
                    public void compensate(PostPayTaskState state) {
                        // 后悔药：把刚才扣走的几件商品原封不动放回货架
                        state.restoreStock();
                    }
                },
                // 第 2 块骨牌：积分（往前 = 送积分；往后退 = 把多送的积分原样扣回来）
                new SagaStep() {
                    @Override
                    public String name() {
                        return "POINTS";
                    }

                    @Override
                    public void execute(PostPayTaskState state) {
                        // 按订单金额给买家加上积分
                        state.addPoints((int) Math.round(state.getOrderAmount()));
                    }

                    @Override
                    public void compensate(PostPayTaskState state) {
                        // 后悔药：把刚才加上的那些积分一分不差扣回来
                        state.deductPoints((int) Math.round(state.getOrderAmount()));
                    }
                },
                // 第 3 块骨牌：通知（往前 = 发成功短信；往后退 = 补发一条“抱歉刚才作废”的回退短信）
                new SagaStep() {
                    @Override
                    public String name() {
                        return "NOTIFICATION";
                    }

                    @Override
                    public void execute(PostPayTaskState state) {
                        // 发一条“付款成功”通知
                        state.addNotification("PAY_OK:" + state.getOrderId());
                    }

                    @Override
                    public void compensate(PostPayTaskState state) {
                        // 发出去的短信收不回来，所以补发一条回退通知，告诉买家刚才那笔不算数
                        state.addNotification("PAY_ROLLBACK:" + state.getOrderId());
                    }
                },
                // 第 4 块骨牌：记账（往前 = 写审计日记，如果捣蛋开关开了就会在这里炸掉！）
                new SagaStep() {
                    @Override
                    public String name() {
                        return "AUDIT";
                    }

                    @Override
                    public void execute(PostPayTaskState state) {
                        // 如果实验打开了捣蛋开关，就在这最后一步故意炸锅，触发前面三步倒着退！
                        if (state.isFailAudit()) {
                            throw new IllegalStateException("记账服务异常");
                        }
                        // 正常情况就稳稳记上一行审计流水
                        state.addAuditLog("AUDIT:" + state.getOrderId());
                    }

                    @Override
                    public void compensate(PostPayTaskState state) {
                        // 后悔药：在账本补写一行“刚才那笔作废”的红字冲正记录
                        state.addAuditLog("AUDIT_VOID:" + state.getOrderId());
                    }
                }
        ));
    }

    /**
     * 指挥整套多米诺骨牌开跑：顺利就全部收工，半路一炸就立刻倒着一步步往回退！
     */
    public SagaResult run(PostPayTaskState state) {
        // “已干完的骨牌小篮子”：每成功走完一块才放进去，方便出事时从最上面一块倒着往外掏
        List<SagaStep> completedSteps = new ArrayList<>();
        // 记下来“正向成功走完了哪些步”的名字，方便报告给外面看
        List<String> executedNames = new ArrayList<>();
        // 记下来“倒着退回去了哪些步”的名字，方便报告给外面看
        List<String> compensatedNames = new ArrayList<>();

        // 第一阶段（往前推多米诺）：按 1 库存 -> 2 积分 -> 3 通知 -> 4 记账 的顺序一步步干
        for (SagaStep step : steps) {
            try {
                // 让当前这块骨牌往前干活
                step.execute(state);
                // 关键细节：一定等这一步真的干成功了，再放进“已干完小篮子”！
                // 这样第 4 步自己炸了的时候，它不在篮子里，就不会傻傻地去撤销根本没干成的第 4 步
                completedSteps.add(step);
                executedNames.add(step.name());
            } catch (RuntimeException ex) {
                // 第二阶段（糟了，半路炸了！立刻倒放多米诺）：
                // 从篮子最顶上（size - 1，也就是最后干完的那一步）倒着数回 0，一块一块吃后悔药：
                // 比如第 4 步记账炸了 -> 先退第 3 步发回退通知 -> 再退第 2 步扣回积分 -> 最后退第 1 步放回库存！
                for (int i = completedSteps.size() - 1; i >= 0; i--) {
                    SagaStep done = completedSteps.get(i);
                    done.compensate(state);
                    compensatedNames.add(done.name());
                }
                // 交回一份清清楚楚的事故复盘报告：失败原因、前面干成了哪几步、倒着退回了哪几步
                return new SagaResult(false, ex.getMessage(), List.copyOf(executedNames), List.copyOf(compensatedNames));
            }
        }
        // 四块骨牌一块没炸、全员通关！完全不用吃后悔药，欢喜收工
        return new SagaResult(true, null, List.copyOf(executedNames), List.of());
    }

    /**
     * 整套流程跑完交回的成绩单：有没有全成功、哪步出错了、顺着干完了哪些步、倒着退回了哪些步。
     */
    public record SagaResult(boolean succeeded,
                             String failureReason,
                             List<String> executedSteps,
                             List<String> compensatedSteps) {
    }
}
