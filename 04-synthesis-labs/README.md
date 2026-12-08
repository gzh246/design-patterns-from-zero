# 04-synthesis-labs：综合辨析与架构推演实验室

> 对应公众号系列 **`#18`（四架构辨析节）**、**`#21 | 策略 vs 状态`**、**`#26（上/下）| 四个“包一层”的模式对比`**、**`#27（上/下）| 同一需求多种解：约束决定模式`** 与 **`番外3 | 过度设计的 8 个信号`**。

学会单个模式只是入门，真正区分高手与新手的是：**当代码长得几乎一样、或同一个需求好几个模式都能解时，如何靠“意图”和“约束”一眼选对架构，并在没必要时克制不用。**

## 实验目录

| 实验包 | 对应篇目 | 核心辨析主题 |
|---|---|---|
| [`lab01_strategy_vs_state`](src/main/java/com/designpatterns/fromzero/labs/lab01_strategy_vs_state/README.md) | `#21` | **双胞胎辨析**：结构同为“接口 + 多实现 + 上下文委托”，策略是“你选”，状态是“它自己变” |
| [`lab02_four_wrappers`](src/main/java/com/designpatterns/fromzero/labs/lab02_four_wrappers/README.md) | `#26上` / `#26下` | **四胞胎辨析 & 叠罗汉实战**：适配器（翻译）/ 装饰器（增强）/ 代理（管控）/ 门面（简化）及三层嵌套拆解（含 Mermaid 图） |
| [`lab03_constraint_architectures`](src/main/java/com/designpatterns/fromzero/labs/lab03_constraint_architectures/README.md) | `#18` / `#27上` / `#27下` | **同一段代码，约束一变，架构大不同**：支付后 4 个任务在 4 套约束下分别长成 Observer / Chain / Pipeline / Saga（含 Mermaid 图） |
| [`lab04_overengineering`](src/main/java/com/designpatterns/fromzero/labs/lab04_overengineering/README.md) | `番外3` | **过度设计的 8 个信号**：30 行清晰配置解析 vs 9 个类 150 行“模式博物馆” |

## 运行本模块测试

```bash
mvn -B -pl 04-synthesis-labs test
```
