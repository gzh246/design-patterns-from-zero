# 05-refactor-katas：5 道电商重构实战 Kata

光看不练假把式。本模块把公众号 **「我爱吃薯条111」**《从零吃透设计模式》中最常在真实电商业务里踩坑的 5 个重构场景，封装成了 5 道**可自动验收的重构练习题（Kata）**。

每道 Kata 都包含完全对等的入口 API，分为两份实现和三类测试：

- **`starter/`**：故意保留设计缺陷与坏味道的原始代码（可正常编译，暴露与 `reference/` 一致的业务入口 API）。
- **`reference/`**：应用对应设计原则/模式重构后的参考解法（严禁在练习时偷看）。
- **测试文件（位于 `src/test/java/com/designpatterns/fromzero/katas/kataXX_*/`）**：
  - `*ReferenceAcceptanceTest`：对 `reference/` 运行完整黑盒业务 + 边界 + 扩展性验收测试（默认 `mvn test` 通过）。
  - `*StarterSmellTest`：复现 `starter/` 当前存在的缺陷/坏味道（默认 `mvn test` 通过，证明问题确实存在）。
  - `*StarterAcceptanceTest`：用与 `ReferenceAcceptanceTest` **完全一致的黑盒业务契约**去测 `starter/`（默认被排除；**在未重构 `starter/` 前必然失败**）。

---

## 5 道 Kata 清单

| Kata | 主题 | 对应系列篇目 | 你要亲手修复的电商事故 / 坏味道 |
|---|---|---|---|
| [`kata01_payment_strategy`](src/main/java/com/designpatterns/fromzero/katas/kata01_payment_strategy/README.md) | 支付渠道策略重构 | `#01`, `#15` 策略模式 | 硬编码 `if-else` 导致无法动态扩展新渠道（如数字人民币），且各分支金额校验遗漏 |
| [`kata02_liskov_coupon`](src/main/java/com/designpatterns/fromzero/katas/kata02_liskov_coupon/README.md) | 膨胀券里氏替换修复 | `#02-下` LSP 里氏替换 | `InflationCoupon` 算出 `-20.0` 元应付金额导致用户余额从 `100.0` 倒涨到 `120.0` |
| [`kata03_order_builder`](src/main/java/com/designpatterns/fromzero/katas/kata03_order_builder/README.md) | 多参数下单建造者重构 | `#06` 建造者模式 | 多参构造参数易传反、缺失必填项与金额不变量校验、字段映射错位 |
| [`kata04_checkout_chain`](src/main/java/com/designpatterns/fromzero/katas/kata04_checkout_chain/README.md) | 下单 5 道风控责任链 | `#18` 责任链模式 | 单体方法硬编码校验、失败后未短路继续往下执行、无法动态插入新风控规则 |
| [`kata05_order_state`](src/main/java/com/designpatterns/fromzero/katas/kata05_order_state/README.md) | 订单状态机消除字符串错别字 | `#20` 状态模式 | Raw `String` 状态与错别字校验漏洞导致未支付订单可发货、已发货订单可取消 |

---

## 练习工作流

### 1. 确认默认测试环境正常（`reference` 与坏味道基线全绿）

```bash
mvn -B -pl 05-refactor-katas test
```

默认构建会运行全部 `*ReferenceAcceptanceTest` 与 `*StarterSmellTest`（**0 失败、0 跳过**）。

### 2. 运行 `starter` 验收测试（确认红灯起点）

```bash
mvn -B -pl 05-refactor-katas test -Pverify-starter
```

该命令通过 Maven Profile `verify-starter` 专门执行 `**/*StarterAcceptanceTest.java`。在开始重构前，你会看到 5 道 Kata 的验收测试全部报红，清晰指出哪些业务契约或扩展性要求尚未满足。

### 3. 动手重构 `starter/`

只修改对应 `kataXX_*/starter/` 下的生产代码（**不要修改任何 `*Test.java` 文件**），保持对外入口类名与方法签名兼容，用合适的设计原则/模式消除缺陷。

### 4. 再次验收直到全绿

```bash
mvn -B -pl 05-refactor-katas test -Pverify-starter
```

当你看到所有 `*StarterAcceptanceTest` 全部通过，再对比 `reference/` 检查设计取舍，这道 Kata 就通关了！
