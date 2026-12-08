# #15 策略模式：告别一屏幕的 if-else

## 1. 线上事故 / 痛点现场

电商运费规则随着配送方式不断膨胀：普通快递按重量算、加急快递加收 15 元、同城闪送按距离算；紧接着产品还要加“次日达”“生鲜冷链”“海外直邮”……

所有算法全挤在一个方法里用 `if-else` 隔开：每加一种新运费算法，就得回来打开老方法插分支，改完还得把旧分支全回归一遍，生怕手滑碰坏线上原有配送逻辑。

## 2. Before 反例与测试锚点

- `before.MonolithicShippingCalculator#calcShippingFee`：把 `"normal"`、`"express"`、`"sameCity"` 硬编码在同一连串 `if-else` 中。
- 测试锚点 `StrategyShippingTest#before_addingNextDayShippingFailsWithoutEditingMonolith`：在不改动核心计算类源码的前提下，直接调用 `"nextDay"` 抛出 `UnsupportedOperationException`。

## 3. After 重构设计

- **策略接口**：`after.ShippingStrategy` 抽象“算运费”契约（`calc(weightKg, distanceKm)`）。
- **独立策略类**：`NormalShipping`、`ExpressShipping`、`SameCityShipping` 各自封装算法，互不干扰。
- **上下文与注册表搭档**：`ShippingCalculator` 持有可随时替换的 `ShippingStrategy`；`ShippingStrategyRegistry` 用 Map 收口“按类型选策略”，新增“次日达”只需注册新类，原有代码**一行不改**（见 `StrategyShippingTest#after_strategiesAreInterchangeableAndExtensible`）。

## 4. 何时别用 / 避坑红线

- **分支极少且基本不变时别上策略**：只有 2~3 个固定枚举且不会扩展时，简单 `if-else` 最直白，没必要拆出一堆类。
- **注意“选策略”那层别漏了收口**：光把计算拆成策略、外层又写一遍 `if-else` 去 `new` 策略是治标不治本；通常与工厂 / Map 注册表配合彻底消除分支。
- **双胞胎区别**：策略模式是由外部决定换哪种算法（算法彼此不相识）；状态模式则是状态自己驱动流转（见 `04-synthesis-labs/lab01_strategy_vs_state`）。

## 5. 完整故事与原文入口

想看从 `#01` 开篇 1,600 行支付重构到 `#15` 正式还债的完整故事，以及老陈关于“策略 + 工厂”的对话，请读公众号 **「我爱吃薯条111」** 原文：  
→ **[`#15 | 策略模式：告别一屏幕的 if-else`](https://mp.weixin.qq.com/s/ybTk7kKT8P76hOndfKkx8w)**

## 推荐 4 步精读顺序

1. **先看反面教材，感受改一处动全身的痛点**：读 [`before/MonolithicShippingCalculator.java`](before/MonolithicShippingCalculator.java)，看三种配送方式如何被焊死在同一个 `if-else` 方法里。
2. **再看策略契约与上下文委托**：读 [`after/ShippingStrategy.java`](after/ShippingStrategy.java) 和 [`after/ShippingCalculator.java`](after/ShippingCalculator.java)，体会“策略只管怎么算、上下文只认抽象接口”。
3. **重点看“策略 + 注册表”如何消灭外层选择分支**：读 [`after/ShippingStrategyRegistry.java`](after/ShippingStrategyRegistry.java)，搞懂 `Map` 查表为什么是策略模式的最佳拍档。
4. **运行单测亲眼验证扩展不改老代码**：读 [`StrategyShippingTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/behavioral/p15_strategy/StrategyShippingTest.java)，并执行单跑命令：
   ```bash
   mvn -B -pl 03-behavioral test -Dtest=StrategyShippingTest
   ```

## 合上代码自检一问

如果你手里那段运费计算只拆了策略类，却在 Controller 里留了一段 `if ("express") new ExpressShipping()`，下个月业务加一个“冷链次日达”，你是不是还得翻出老代码改一遍？
