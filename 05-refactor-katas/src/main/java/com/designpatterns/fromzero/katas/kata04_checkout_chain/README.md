# Kata 04：下单 5 道风控责任链重构（Chain of Responsibility）

> 对应公众号 **`#18 | 责任链模式：提交订单 5 道关`**

## 问题描述

打开 `starter/CheckoutService.java`，所有下单前置校验（登录 → 地址 → 库存 → 限购 → 风控）被硬塞进一个 `submit(...)` 方法里：

1. **没有严格短路**：即便第 1 关 `LOGIN` 就失败了，后面的 `ADDRESS`/`STOCK`/`LIMIT`/`RISK` 依然全部执行并覆盖 `failedStep`，导致未登录请求也暴露库存/风控结果。
2. **无法扩展新关卡**：`addHandler(CheckoutHandler)` 是空实现，运营临时要求在大促前追加“黄牛黑名单拦截（`ANTI_SCALPER`）”时，只能回头改核心类。

## 重构约束

- 只修改 `kata04_checkout_chain/starter/` 下的源码，不改动任何测试文件。
- 保持 `CheckoutRequest`、`CheckoutResult`、`CheckoutHandler`、`CheckoutService` 的公开签名完全兼容。

## 验收标准

1. **顺序与严格短路**：默认链条按 `LOGIN -> ADDRESS -> STOCK -> LIMIT -> RISK` 依次校验；任一关卡失败立即短路返回，后续关卡不得出现在 `executedSteps` 中。
2. **全部关卡明细**：合法请求返回 `approved=true`，`executedSteps` 包含完整 5 步（及额外追加的节点）。
3. **动态追加节点**：调用 `addHandler(CheckoutHandler)` 追加第 6 步规则后，新节点在前面 5 步通过后生效且同样支持短路。

## 提示（Hints）

- 将 5 个校验各自拆为继承 `CheckoutHandler` 的独立节点类，复用 `CheckoutHandler.handle(...)` 已经提供的短路骨架。
- 在 `CheckoutService` 维护 `head` 与 `tail` 指针（或链式装配），让 `addHandler(...)` 能在尾部干净挂载自定义节点。

## 代码与测试导航

- **动手起点（`starter/`）**：[`CheckoutService.java`](starter/CheckoutService.java) | [`CheckoutHandler.java`](starter/CheckoutHandler.java)
- **验收测试（通关标准）**：[`Kata04StarterAcceptanceTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata04_checkout_chain/Kata04StarterAcceptanceTest.java)（坏味道复现：[`Kata04StarterSmellTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata04_checkout_chain/Kata04StarterSmellTest.java)）
- **参考解法（通关后再对照 `reference/`）**：[`CheckoutService.java`](reference/CheckoutService.java) | [`CheckoutHandler.java`](reference/CheckoutHandler.java) | [`Kata04ReferenceAcceptanceTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata04_checkout_chain/Kata04ReferenceAcceptanceTest.java)

## 验证命令

```bash
mvn -B -pl 05-refactor-katas test -Pverify-starter -Dtest=Kata04StarterAcceptanceTest
```

## 通关后自检一问

> 观察 [`CheckoutHandler.java`](reference/CheckoutHandler.java) 中的 `handle(...)` 方法为什么被声明为 `final`，且内部只把 `validate(request)` 留给子类重写？如果把短路判断交由每个子类自己手写，容易滋生什么 Bug？
