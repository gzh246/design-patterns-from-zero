# Lab 03：同一段代码，约束一变，架构大不同

> 对应公众号 **[`#18 | 责任链模式（四架构辨析节）`](https://mp.weixin.qq.com/s/9PXleMlcV6MzvjXDKROPLg)** 与 **[`#27（上）| 同一需求多种解：决定用哪个模式的，是约束`](https://mp.weixin.qq.com/s/onAMIsADu__-pNjwIV65fQ) / [`#27（下）| 同一需求多种解：决定用哪个模式的，是约束`](https://mp.weixin.qq.com/s/dqfcKovozsMO53kSlrXW8A)**

## 1. 同一个起点需求

> 支付成功后，系统要完成 4 件事：**扣库存、发通知、加积分、记日志**。

需求的文字描述一模一样，但它们背后的**约束**一变，最优架构就从观察者、跳到责任链、再到管道、最后到 Saga：

| 约束条件 | 最优架构 | 包路径 | 核心特性 |
|---|---|---|---|
| **彼此独立，谁也不等谁** | **观察者（Observer）** | `observer/` | 一对多异步广播；单订阅者失败不影响其他任务 |
| **有先后，前面失败后面必须停** | **责任链（Chain）** | `chain/` | 串行关卡，任一环拦截即短路返回，后续不再执行 |
| **每步必跑完，后步用前步结果** | **管道（Pipeline）** | `pipeline/` | 数据沿流水线层层加工传递（算实付 → 算积分 → 通知 → 汇总账本） |
| **要么全成，要么全回滚** | **Saga 补偿事务** | `saga/` | 记账失败时对已执行的库存、积分、通知按**逆序补偿**，恢复一致性 |

## 2. Mermaid 四架构演进对比图

```mermaid
flowchart TB
    Start[同一需求: 支付后扣库存/发通知/加积分/记日志]

    Start -->|约束1: 独立并发互不等| Obs[Observer 观察者异步广播]
    Obs --> O1[扣库存]
    Obs --> O2[发通知]
    Obs --> O3[加积分]
    Obs --> O4[记日志]

    Start -->|约束2: 前失败后必停| Chn[Chain 责任链串行可中断]
    Chn --> C1[扣库存] -->|成功| C2[发通知] -->|成功| C3[加积分] -->|成功| C4[记日志]
    C1 -.->|库存不足: 立即短路| Abort[直接终止]

    Start -->|约束3: 必走完且传加工数据| Pip[Pipeline 管道数据流]
    Pip --> P1[算实付金额] -->|actualPaid| P2[按实付算积分] -->|points| P3[发汇总通知] -->|summary| P4[落完整审计账本]

    Start -->|约束4: 要么全成要么全退| Sag[Saga 正向执行与逆向补偿]
    Sag --> S1[扣库存] --> S2[加积分] --> S3[发通知] --> S4[记账失败]
    S4 -.->|逆序补偿| R3[发回退通知] -.-> R2[扣回积分] -.-> R1[恢复库存]
```

## 3. 老陈的“选模式四步流程”（#27 下）

1. **先问要不要用模式？** 简单且不变直接写，大多数代码不需要模式。
2. **找出什么在变？** 确定变化落在创建、结构还是行为。
3. **摸清变化的约束？** 独立 vs 可中断 vs 传数据 vs 要回滚？
4. **验证代价值不值？** 引入的类数、间接层、内存代价是否划算。

## 4. 推荐精读步骤

1. **先看共享起点账本**：打开 [`PostPayTaskState.java`](PostPayTaskState.java)，确认四套架构面对的是同一份业务数据（库存、积分、通知、审计日志）。
2. **并排对照“失败时不拦别人”与“失败即刻短路”**：先看 [`PostPayEventBus.java`](observer/PostPayEventBus.java) 里的 `try/catch` 故障隔离，再看 [`PostPayHandler.java`](chain/PostPayHandler.java) 与 [`ChainHandlers.java`](chain/ChainHandlers.java) 里的非 `null` 即短路返回。
3. **再看“数据接力加工”与“失败逆序回滚”**：依次精读 [`PaymentPipeline.java`](pipeline/PaymentPipeline.java)（含 [`SettlementContext.java`](pipeline/SettlementContext.java)）与 [`PaymentSagaOrchestrator.java`](saga/PaymentSagaOrchestrator.java) 的正向入栈 + `catch` 逆序补偿循环。
4. **单跑对照测试亲眼看 4 种分支结果**：打开 [`Lab03ConstraintArchitecturesTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/labs/Lab03ConstraintArchitecturesTest.java)，运行：
   ```bash
   mvn -B -pl 04-synthesis-labs -Dtest=Lab03ConstraintArchitecturesTest test
   ```

## 5. 合上代码自检一问

> 在 [`PaymentSagaOrchestrator.java`](saga/PaymentSagaOrchestrator.java) 的 `run` 方法里，为什么必须把 `completedSteps.add(step)` 写在 `step.execute(state)` **之后**，而且补偿循环要从 `completedSteps.size() - 1` **倒着往 0 遍历**？如果正着补偿或者提前 `add`，各自会出什么线上事故？

## 6. 完整故事与原文入口

想看评审会现场推演与老陈手把手带走“四步流程”，请读公众号 **「我爱吃薯条111」** 原文：[`#27（上）| 同一个需求，好几个模式都能解，到底用哪个？`](https://mp.weixin.qq.com/s/onAMIsADu__-pNjwIV65fQ) / [`#27（下）| 同一个需求，好几个模式都能解，到底用哪个？`](https://mp.weixin.qq.com/s/dqfcKovozsMO53kSlrXW8A)。
