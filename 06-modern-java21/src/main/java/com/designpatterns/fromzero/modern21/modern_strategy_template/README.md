# 现代策略与模板方法（含 Lambda 边界红线）

> 对应公众号 **`番外6 | Java 8 到 21：哪些设计模式被新语法"干掉"了？`**（第一刀 & 边界红线）

## 1. 什么变轻了？

- **策略模式（`classic/` vs `modern/ModernShippingStrategies`）**：当每种算法只是 1~3 行的纯公式时，`Map<String, BiFunction<...>>` 直接替代“1 个接口 + N 个小类 + 1 个工厂”。
- **模板方法（`classic/ClassicAbstractOrderFlow` vs `modern/ModernOrderFlow`）**：用 `Consumer` 把变化步骤作为函数参数传进骨架，省去抽象父类与继承树，天然符合合成复用原则。

## 2. 三条红线：什么时候千万别硬塞 Lambda？（`boundary/`）

1. **逻辑超过十几行或需多步配合**：把几十行风控/冷链校验硬塞进 `Map` Lambda，线上报错堆栈只剩 `lambda$...` 匿名帧（复现见 `GiantLambdaIncident`），半夜排查极其痛苦；独立具名类 `ColdChainShippingStrategy` 堆栈清晰指出类名与方法名。
2. **需要依赖注入**：策略里需要注入 HTTP 客户端、Mapper、配置中心时，独立具名组件比把十几个依赖传进 Lambda 干净得多。
3. **需要独立单测与清晰故障边界**。

## 3. 推荐精读步骤

1. **先看策略演进**：对比传统写法 [`ClassicShippingStrategy.java`](classic/ClassicShippingStrategy.java)（及 [`ClassicNormalShipping.java`](classic/ClassicNormalShipping.java)）与现代写法 [`ModernShippingStrategies.java`](modern/ModernShippingStrategies.java)，感受 `BiFunction` + `Map.of` 如何把 4 个文件压成 15 行。
2. **再看模板演进**：对比 [`ClassicAbstractOrderFlow.java`](classic/ClassicAbstractOrderFlow.java) 与 [`ModernOrderFlow.java`](modern/ModernOrderFlow.java)，体会 `Consumer` 回调如何用组合替换抽象继承树。
3. **重点看边界红线**：打开反例 [`GiantLambdaIncident.java`](boundary/GiantLambdaIncident.java) 与正例 [`ColdChainShippingStrategy.java`](boundary/ColdChainShippingStrategy.java)，再运行 [`ModernStrategyTemplateTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/modern21/ModernStrategyTemplateTest.java) 观察两条异常堆栈的真实差异：
   ```bash
   mvn -B -Pjava21 -pl 06-modern-java21 -Dtest=ModernStrategyTemplateTest test
   ```

## 4. 合上代码自检一问

> 团队里有人提议把所有支付渠道（每个渠道内部都有 50 行签名验签、重试和 HTTP 调用）全重构进一个 `Map<String, Function<...>>` 里“消灭策略类”。结合本实验的 `boundary/` 对照，你会给出哪两条最硬的反驳理由？

## 5. 完整故事与原文入口

想看小周 PR 评论翻车、老陈自曝半夜查 `lambda$process$3` 黑历史的完整故事，请读公众号 **「我爱吃薯条111」** 原文：`番外6 | Java 8 到 21：哪些设计模式被新语法"干掉"了？`。
