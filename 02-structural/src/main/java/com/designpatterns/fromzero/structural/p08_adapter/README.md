# #08 | 适配器模式：对接顺心达物流 SDK

## 1. 线上事故 / 痛点现场

公司新接物流商“顺心达”，对方只给了一个改不了源码的第三方 SDK（jar 包）。
- 我们系统内部几十处发货逻辑早就统一依赖 `Shipping#ship(String address, double weight)`，返回运单号 `String`。
- 顺心达 SDK 的 `SunxindaClient` 方法名、入参、返回值全对不上：`DeliveryResult createDelivery(DeliveryRequest request)`。

硬把系统里几十处 `shipping.ship(...)` 改成调 `createDelivery(...)`？下次再换第三家物流商又得翻修整个系统；对方 jar 包又改不动，两边彻底卡死。

## 2. Before 反例与测试锚点

- `before.OrderDispatchService`：原本只认识 `Shipping` 接口；当传入未适配的第三方 `SunxindaClient` 时，由于接口签名不兼容，直接抛出 `UnsupportedOperationException`。
- 测试锚点：`AdapterPatternTest#before_sunxindaClientIsIncompatibleWithShippingInterface` 复现未适配第三方 SDK 无法直接接入内部调度入口的痛点。

## 3. After 重构设计

用**对象适配器（组合）**在中间加一个“转换插头”：
- `after.SunxindaAdapter` 对外 `implements Shipping`，让系统几十处调用点完全无感；
- 对内 `private final SunxindaClient client` 揣着第三方对象，把 `(address, weight)` 包装成 `DeliveryRequest`，调用 `createDelivery`，再把 `DeliveryResult.getTrackingNo()` 翻译回 `String`。
- 验证测试：`AdapterPatternTest#after_sunxindaAdapterTranslatesCallsSeamlesslyThroughShipping` 证明原有 `OrderDispatchService` 一行不改即可同时调度 `SfShipping` 与 `SunxindaAdapter`。

## 4. 何时别用 / 避坑红线

- **适配器是“现实补丁”**：如果是自己从头设计的新模块，应直接统一接口，别刻意造两套接口再写适配器。
- **优先对象适配器（组合），慎用类适配器（继承）**：Java 单继承且第三方类可能是 `final`，用组合把第三方对象“揣兜里”最稳妥。
- **与装饰器/代理/门面的区别**：适配器包完**接口变了**（翻译，让你能用）；装饰器接口不变功能更强；代理接口不变控制访问；门面包一坨子系统。

## 5. 完整故事与老陈对话入口

想看“转换插头”比喻、类适配器 vs 对象适配器讨论以及 JDK `InputStreamReader` 剖析，请阅读公众号 **「我爱吃薯条111」** 系列文章：  
→ **[`#08 | 适配器模式：接口对不上，又必须让它们一起干活`](https://mp.weixin.qq.com/s/TD7ga1dyGmaqbq-B7NGQ8Q)**（见 [全系列篇目索引](../../../../../../../../../docs/ARTICLE_MAPPING.md)）

## 推荐 4 步精读顺序

1. **看痛点反例**：打开 [`before/SunxindaClient.java`](before/SunxindaClient.java) 和 [`before/OrderDispatchService.java`](before/OrderDispatchService.java)，看清顺心达 SDK 的方法名、入参、返回值如何与内部 `Shipping` 接口三处对不上号。
2. **看标准接口与核心翻译器**：打开 [`after/Shipping.java`](after/Shipping.java) 和 [`after/SunxindaAdapter.java`](after/SunxindaAdapter.java)，重点对照“对外 `implements Shipping` + 对内组合持有 `SunxindaClient`”的三步翻译过程。
3. **看调用方零改动**：打开 [`after/OrderDispatchService.java`](after/OrderDispatchService.java)，确认业务调度入口只认 `Shipping`，接入第三方 SDK 无需改一行旧代码。
4. **跑对比测试验证**：阅读 [`AdapterPatternTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/structural/p08_adapter/AdapterPatternTest.java) 并执行单跑命令验证 Before 报错与 After 丝滑适配：
   ```bash
   mvn -B -pl 02-structural test -Dtest=AdapterPatternTest
   ```

## 合上代码自检一问

> 如果顺心达物流模块是你们团队自己从零写的内部代码，还需要专门包一层 `SunxindaAdapter` 吗？如果它确实是改不动的外部 jar 包，为什么推荐把 `SunxindaClient`“揣兜里（组合）”而不是 `extends SunxindaClient`（继承）？
