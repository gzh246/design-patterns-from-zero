# Lab 01：策略 vs 状态 —— 这对双胞胎到底差在哪？

> 对应公众号 **[`#21 | 策略 vs 状态：这对双胞胎到底差在哪？`](https://mp.weixin.qq.com/s/PU8bxm3Tn2O-azrYWxBz8A)**

## 1. 为什么它们长得几乎一模一样？

把 `strategy/` 和 `state/` 并排放在一起看，两者骨架完全一致：**一个接口 + 多个实现类 + 上下文持有接口并把活委托出去**。

- `strategy.ShippingCalculator` 持有 `ShippingStrategy`（`NormalShipping` / `ExpressShipping` / `SameCityShipping`）
- `state.OrderContext` 持有 `OrderState`（`UnpaidState` / `PaidState` / `ShippedState` / `CompletedState`）

## 2. 一锤定音：一个是“你选”，一个是“它自己变”

| 维度 | 策略模式（`strategy/`） | 状态模式（`state/`） |
|---|---|---|
| 一句话 | 同一件事的多种做法，**由外部挑选** | 一个对象的多个阶段，**内部自动流转** |
| 谁决定切换 | **调用方外部**显式传入（`new ShippingCalculator(new ExpressShipping())`） | **状态实现自己**（`UnpaidState#pay` 内部调用 `order.transitionTo(new PaidState())`） |
| 成员间关系 | 互不相识，平行独立（`NormalShipping` 不知道 `ExpressShipping`） | 互相认识，知道下家是谁（`UNPAID -> PAID -> SHIPPED -> COMPLETED`） |
| 生命周期行为 | 通常选定一个用到底，本身不会自发切换 | 随业务动作不断自动推进，并拦截非法操作（未支付不能发货） |
| 生活类比 | 出门选交通工具（打车 / 地铁 / 大巴） | 红绿灯（红 → 绿 → 黄 自动转） |

## 3. 推荐精读步骤

1. **先看策略上下文**：打开 [`ShippingCalculator.java`](strategy/ShippingCalculator.java) 与 [`ShippingStrategy.java`](strategy/ShippingStrategy.java)，重点看 `setStrategy(...)` 如何把切换权完全交给外部调用方，以及各运费实现（如 [`NormalShipping.java`](strategy/NormalShipping.java)）之间为什么互不相识。
2. **再并排看状态上下文**：打开 [`OrderContext.java`](state/OrderContext.java) 与 [`UnpaidState.java`](state/UnpaidState.java) / [`PaidState.java`](state/PaidState.java)，重点看 `transitionTo(...)` 为什么不加 `public`，以及每个状态如何在业务动作里主动决定下一站并拦住非法越级操作。
3. **跑对照测试验证直觉**：打开 [`Lab01StrategyVsStateTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/labs/Lab01StrategyVsStateTest.java)，单跑本实验测试：
   ```bash
   mvn -B -pl 04-synthesis-labs -Dtest=Lab01StrategyVsStateTest test
   ```

## 4. 合上代码自检一问

> 如果你在代码评审里看到一个“接口 + 多个实现 + 上下文持有接口”的结构，不看类名只看代码逻辑，**看哪两个位置**就能在一分钟内断定它究竟是策略模式还是状态模式？（提示：看切换入口是否对外公开，以及实现类里有没有 `new` 另一个兄弟实现类。）

## 5. 完整故事与原文入口

想看老陈用“出门选交通工具 vs 红绿灯”掰扯双胞胎的完整对话，请读公众号 **「我爱吃薯条111」** 原文：[`#21 | 策略 vs 状态：这对双胞胎到底差在哪？`](https://mp.weixin.qq.com/s/PU8bxm3Tn2O-azrYWxBz8A)。
