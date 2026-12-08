# Kata 01：支付渠道策略重构（Strategy + OCP）

> 对应公众号 **`#01 开篇`** & **`#15 策略模式`**

## 问题描述

打开 `starter/PaymentService.java`，你会看到典型的“一屏幕 `if-else` 支付路由器”：

1. **违反开闭原则**：`ALIPAY`、`WECHAT`、`UNIONPAY` 硬编码在同一个 `checkout(...)` 方法里，`registerStrategy(...)` 形同虚设，业务要求新接 `DIGITAL_RMB`（数字人民币）或 `PAY_LATER`（先用后付）时必须修改核心类。
2. **重复逻辑漏校验**：`ALIPAY` 和 `WECHAT` 分支里复制了 `amount <= 0` 校验，但 `UNIONPAY` 分支复制漏掉了，导致负数金额也能生成 `"PAID"` 回执。

## 重构约束

- 只修改 `kata01_payment_strategy/starter/` 下的源码，不改动任何测试文件。
- 保持 `PaymentRequest`、`PaymentReceipt`、`PaymentStrategy`、`PaymentService` 的公开签名完全兼容。

## 验收标准

1. **原有渠道行为不变**：
   - `ALIPAY` / `WECHAT`：非 VIP 手续费率 `0.6%`，VIP 免手续费。
   - `UNIONPAY`：费率 `0.3%`。
2. **统一入参校验**：空请求、空订单号、空渠道、`amount <= 0` 在所有渠道下均抛出 `IllegalArgumentException`。
3. **支持零修改扩展**：通过 `registerStrategy(PaymentStrategy)` 注册新渠道（如 `DIGITAL_RMB`）后，无需改动 `PaymentService` 即可完成支付，且 `supportedChannels()` 包含新渠道。

## 提示（Hints）

- 将统一的前置校验（订单号、金额、渠道非空）收口在 `PaymentService.checkout(...)` 入口，再按标准化后的渠道码从 `Map<String, PaymentStrategy>` 路由。
- 把 `ALIPAY`、`WECHAT`、`UNIONPAY` 各自拆成独立的 `PaymentStrategy` 实现类，在无参构造函数中自动注册默认渠道。

## 代码与测试导航

- **动手起点（`starter/`）**：[`PaymentService.java`](starter/PaymentService.java) | [`PaymentStrategy.java`](starter/PaymentStrategy.java)
- **验收测试（通关标准）**：[`Kata01StarterAcceptanceTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata01_payment_strategy/Kata01StarterAcceptanceTest.java)（坏味道复现：[`Kata01StarterSmellTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata01_payment_strategy/Kata01StarterSmellTest.java)）
- **参考解法（通关后再对照 `reference/`）**：[`PaymentService.java`](reference/PaymentService.java) | [`AlipayStrategy.java`](reference/AlipayStrategy.java) | [`Kata01ReferenceAcceptanceTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata01_payment_strategy/Kata01ReferenceAcceptanceTest.java)

## 验证命令

```bash
mvn -B -pl 05-refactor-katas test -Pverify-starter -Dtest=Kata01StarterAcceptanceTest
```

## 通关后自检一问

> 同样是把 `ALIPAY` / `WECHAT` / `UNIONPAY` 拆成独立类，为什么还要在 `PaymentService.checkout(...)` 入口统一校验 `amount <= 0` 和规范化渠道码大小写，而不是让每个 `PaymentStrategy` 各自校验一遍？
