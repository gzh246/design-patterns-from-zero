# Kata 05：订单状态机消除字符串漏洞（State）

> 对应公众号 **`#20 | 状态模式：未支付订单误发货与字符串错别字`**

## 问题描述

打开 `starter/OrderContext.java`，订单状态靠一根裸 `String status` 和四散在 `pay()`、`ship()`、`confirmDelivery()`、`cancel()` 里的 `if-else` 硬撑：

1. **未支付直接发货**：`ship()` 漏判了 `UNPAID`，导致未支付订单直接被发走。
2. **终态/后续态保护缺失**：`SHIPPED` 状态还能 `cancel()`、`CANCELLED` 状态还能重新 `pay()`、`UNPAID` 状态还能直接 `confirmDelivery()`。

## 重构约束

- 只修改 `kata05_order_state/starter/` 下的源码，不改动任何测试文件。
- 保持 `OrderContext(String orderId)` 及 `getOrderId()`、`getStatus()`、`pay()`、`ship()`、`confirmDelivery()`、`cancel()`、`getTransitionLog()` 签名完全兼容；状态名称保持 `"UNPAID"`、`"PAID"`、`"SHIPPED"`、`"COMPLETED"`、`"CANCELLED"`。

## 验收标准

1. **合法流转路径**：
   - `UNPAID -> PAID -> SHIPPED -> COMPLETED`
   - `UNPAID -> CANCELLED`
   - `PAID -> CANCELLED`
2. **全状态非法动作拦截**：任何非法动作（如 `UNPAID.ship()`、`SHIPPED.cancel()`、`CANCELLED.pay()`、`PAID.confirmDelivery()`、重复操作等）均必须抛出 `IllegalStateException`，且**不能破坏或改变原状态与流转日志**。

## 提示（Hints）

- 定义 `OrderState` 接口，将 5 个状态拆分为 `UnpaidState`、`PaidState`、`ShippedState`、`CompletedState`、`CancelledState`。
- `OrderContext` 把每个动作直接委托给当前 `OrderState` 对象，彻底消灭散落的 `if-else` 字符串判断。

## 代码与测试导航

- **动手起点（`starter/`）**：[`OrderContext.java`](starter/OrderContext.java)
- **验收测试（通关标准）**：[`Kata05StarterAcceptanceTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata05_order_state/Kata05StarterAcceptanceTest.java)（坏味道复现：[`Kata05StarterSmellTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata05_order_state/Kata05StarterSmellTest.java)）
- **参考解法（通关后再对照 `reference/`）**：[`OrderContext.java`](reference/OrderContext.java) | [`OrderState.java`](reference/OrderState.java) | [`UnpaidState.java`](reference/UnpaidState.java) | [`Kata05ReferenceAcceptanceTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata05_order_state/Kata05ReferenceAcceptanceTest.java)

## 验证命令

```bash
mvn -B -pl 05-refactor-katas test -Pverify-starter -Dtest=Kata05StarterAcceptanceTest
```

## 通关后自检一问

> 如果未来电商业务要新增一个「`REFUNDING`（退款中）」状态，对比重构前的 `starter/OrderContext`（裸 `String` + `if-else`）和重构后的状态模式，**编译器在哪个版本里能逼着你把该状态下所有动作（`pay / ship / confirmDelivery / cancel`）都想清楚、不留遗漏**？
