package com.designpatterns.fromzero.labs;

import com.designpatterns.fromzero.labs.lab03_constraint_architectures.PostPayTaskState;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.chain.ChainHandlers;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.chain.PostPayHandler;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.observer.ObserverTaskImplementations;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.observer.PostPayEventBus;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.pipeline.PaymentPipeline;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.pipeline.SettlementContext;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.saga.PaymentSagaOrchestrator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【Lab 03 手把手对照实验】同一个需求，只改一条规矩（约束），就长出 4 套完全不同的架构！
 *
 * 需求永远是那 4 件小事：买家付完钱以后，要扣库存、发通知、加积分、记审计账。
 * 下面 4 个实验请你一口气对比着看：
 * 1. 观察者（大喇叭）：四个人各自去干，扣库存摔倒了，另外三个人照样稳稳干完；
 * 2. 责任链（安检门）：第一道库存门亮红灯，后面发通知、加积分、记账全部取消；
 * 3. 管道（工厂流水线）：每一站必须走完，上一站算好的数字装进托盘传给下一站接着算；
 * 4. 多米诺倒着退（出错撤回）：前 3 步干完、第 4 步记账突然炸了，立刻倒着一步步退回原样！
 */
class Lab03ConstraintArchitecturesTest {

    @Test
    void observer_runsAllIndependentTasksAsynchronouslyEvenIfOneFails() {
        // 实验 1（大喇叭观察者）：把四个独立的小帮手全都报名订阅到大喇叭上
        PostPayEventBus bus = new PostPayEventBus();
        bus.subscribe(ObserverTaskImplementations.inventoryObserver());
        bus.subscribe(ObserverTaskImplementations.notificationObserver());
        bus.subscribe(ObserverTaskImplementations.pointsObserver());
        bus.subscribe(ObserverTaskImplementations.auditObserver());

        // 故意准备一份“货不够”的账本：买家要买 5 件，但货架上只剩 2 件（初始积分 10 分，订单 120 元）
        PostPayTaskState state = new PostPayTaskState("ORD-OBS", 120.0, 5, 2, 10);
        // 开 4 条并行跑道，大喇叭一喊四个人同时开跑，join() 等大家全部跑完再验收
        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            bus.publishAsync(state, pool).join();
        } finally {
            pool.shutdown();
        }

        // 验收看重点：1 号库存小帮手摔倒了（库存仍是 2、摔跤本多了 1 条），
        // 但另外 3 个人丝毫没受影响——积分照样变成 10+120=130，通知发了，审计账也记好了！
        assertEquals(2, state.getStock());
        assertEquals(1, bus.getFailures().size());
        assertEquals(130, state.getPoints());
        assertEquals(List.of("PAY_OK:ORD-OBS"), state.getNotifications());
        assertEquals(List.of("AUDIT:ORD-OBS"), state.getAuditLogs());
    }

    @Test
    void chain_abortsImmediatelyWhenStockCheckFailsSoNotifyAndPointsNeverRun() {
        // 实验 2（安检门责任链）：把 4 道安检门首尾相连排成一队：库存 -> 通知 -> 积分 -> 审计
        PostPayHandler head = ChainHandlers.stockHandler();
        head.linkWith(ChainHandlers.notificationHandler())
                .linkWith(ChainHandlers.pointsHandler())
                .linkWith(ChainHandlers.auditHandler());

        // 喂给它和上面一模一样的“货不够”账本（要买 5 件、只剩 2 件），看看换了架构后结果多么相反！
        PostPayTaskState state = new PostPayTaskState("ORD-CHN", 120.0, 5, 2, 10);
        PostPayHandler.ChainOutcome outcome = head.handle(state);

        // 验收看重点：第 1 道库存安检门一发现货不够立刻亮红灯叫停（STOCK_INSUFFICIENT），一道关也没过！
        assertFalse(outcome.completed());
        assertEquals("STOCK_INSUFFICIENT", outcome.abortedReason());
        assertTrue(outcome.executedSteps().isEmpty());
        // 后面的发通知、加积分（仍是 10 分）、记审计账全部取消，一条也没执行！
        assertEquals(10, state.getPoints());
        assertTrue(state.getNotifications().isEmpty());
        assertTrue(state.getAuditLogs().isEmpty());
    }

    @Test
    void pipeline_transformsAndPassesDataAcrossAllMandatoryStages() {
        // 实验 3（工厂流水线管道）：原价 200 元，买了 1 件（货架有 10 件），初始积分 0
        PostPayTaskState state = new PostPayTaskState("ORD-PIP", 200.0, 1, 10, 0);
        // 把大账本和一张 35 元优惠券一起装进“流水线托盘”：
        // 第 1 站算出实付 200 - 35 = 165 元放回托盘 -> 第 2 站看着托盘里的 165 元（不是 200！）算出 165 分
        SettlementContext input = new SettlementContext(state, 35.0);

        // 开动 4 站传送带，接回最终满载成品的大托盘
        SettlementContext output = PaymentPipeline.defaultPostPayPipeline().execute(input);

        // 验收看重点：货架少 1 件变 9，实付 165 元，积分 165 分，总账汇总齐全，4 个工位盖章一个没少！
        assertEquals(9, state.getStock());
        assertEquals(165.0, output.getActualPaidAmount(), 0.001);
        assertEquals(165, output.getPointsEarned());
        assertEquals(165, state.getPoints());
        assertEquals("order=ORD-PIP,actual=165.0,points=165", output.getSummary());
        assertEquals(4, output.getStageHistory().size());
    }

    @Test
    void saga_compensatesPreviouslySucceededStepsInReverseOrderWhenAuditFails() {
        // 实验 4（多米诺倒着退）：初始库存 10 件、初始积分 50 分，买 2 件花 150 元
        PostPayTaskState state = new PostPayTaskState("ORD-SAG", 150.0, 2, 10, 50);
        // 打开捣蛋开关：故意让最后第 4 步“记账（AUDIT）”突然炸掉！
        state.setFailAudit(true);

        // 开跑多米诺：前 3 步先稳稳干完，第 4 步一炸立刻触发倒着退！
        PaymentSagaOrchestrator.SagaResult result = PaymentSagaOrchestrator.defaultPostPaySaga().run(state);

        assertFalse(result.succeeded());
        assertEquals("记账服务异常", result.failureReason());
        // 核对正向跑完的 3 块骨牌：1 库存 -> 2 积分 -> 3 通知（第 4 块自己炸了，不算干完）
        assertEquals(List.of("STOCK", "POINTS", "NOTIFICATION"), result.executedSteps());
        // 核对倒着退回的顺序：发回退通知 -> 扣回积分 -> 退回库存（严格像倒放电影一样！）
        assertEquals(List.of("NOTIFICATION", "POINTS", "STOCK"), result.compensatedSteps());
        // 最终账本像没发生过一样干干净净：库存回到 10，积分回到 50，通知箱补发了一条回退提醒 PAY_ROLLBACK！
        assertEquals(10, state.getStock());
        assertEquals(50, state.getPoints());
        assertEquals(List.of("PAY_OK:ORD-SAG", "PAY_ROLLBACK:ORD-SAG"), state.getNotifications());
    }
}
