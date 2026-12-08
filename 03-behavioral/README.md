# 03-behavioral：行为型设计模式实验室

> 对应公众号系列 **`#15` ~ `#25`**（不含 `#21 策略 vs 状态` 专题，该专题归入 `04-synthesis-labs`）以及 **`#番外1 解释器模式`**。

本模块聚焦**对象之间如何协作、职责如何划分、流程与状态如何隔离变化**，共包含 **11 个完整 Before/After 电商事故实验**：

| 包路径 | 对应篇目 | 核心事故 / 痛点场景 | 重构核心设计 |
|---|---|---|---|
| [`p15_strategy`](src/main/java/com/designpatterns/fromzero/behavioral/p15_strategy/README.md) | `#15 策略模式` | 一屏幕运费 `if-else` 改一处动全身 | `ShippingCalculator` + `ShippingStrategy` + 注册表 |
| [`p16_template_method`](src/main/java/com/designpatterns/fromzero/behavioral/p16_template_method/README.md) | `#16 模板方法模式` | 支付宝/微信/花呗各抄一套流程，加风控漏改花呗出漏洞 | `AbstractPayService#pay`（`final` 骨架）+ `doPay` 抽象步 |
| [`p17_observer`](src/main/java/com/designpatterns/fromzero/behavioral/p17_observer/README.md) | `#17 观察者模式` | `paySuccess()` 硬编码下游调用，越长越肥 | `OrderEventBus` + 动态订阅/退订 `OrderObserver` |
| [`p18_chain`](src/main/java/com/designpatterns/fromzero/behavioral/p18_chain/README.md) | `#18 责任链模式`（含 Mermaid） | 下单 5 道校验焊死在单个方法，无法插关/调序/复用 | `OrderHandler` 链（登录→地址→库存→限购→风控）短路拦截 |
| [`p19_command`](src/main/java/com/designpatterns/fromzero/behavioral/p19_command/README.md) | `#19 命令模式` | 批量改价 `99.0` 手抖成 `9.9` 无法撤销 | `UpdatePriceCommand` + `CommandInvoker#undoLast()` |
| [`p20_state`](src/main/java/com/designpatterns/fromzero/behavioral/p20_state/README.md) | `#20 状态模式`（含 Mermaid） | `String` 状态 `"己支付"` 错别字放行未支付订单发货 | `OrderState`（`Unpaid -> Paid -> Shipped`）自驱动状态机 |
| [`p22_iterator`](src/main/java/com/designpatterns/fromzero/behavioral/p22_iterator/README.md) | `#22 迭代器模式` | 数组/List/树形分类三套遍历漏递归，在售商品少算 4,000 个 | `CatalogCollection#iterator()` 统一 `Iterator<Product>` 遍历 |
| [`p23_mediator`](src/main/java/com/designpatterns/fromzero/behavioral/p23_mediator/README.md) | `#23 中介者模式` | 下单页控件网状互相调用，选优惠券带崩积分与提交按钮 | `OrderPageMediator` 将蜘蛛网收口为星型调度 |
| [`p24_visitor`](src/main/java/com/designpatterns/fromzero/behavioral/p24_visitor/README.md) | `#24 访问者模式`（含 Mermaid） | `instanceof` 瀑布漏掉新类型/新操作且污染商品实体 | `Product#accept(ProductVisitor)` 双重分派 |
| [`p25_memento`](src/main/java/com/designpatterns/fromzero/behavioral/p25_memento/README.md) | `#25 备忘录模式` | 大促 `ActivityConfig` 覆盖后无法回退到上午配置 | `ConfigHistory` + `ConfigMemento` 不破坏封装的快照恢复 |
| [`p29_interpreter`](src/main/java/com/designpatterns/fromzero/behavioral/p29_interpreter/README.md) | `#番外1 解释器模式` | `String.split` 解析嵌套括号 `(age > 18 OR vip == true) AND spend >= 1000` 崩溃 | 递归语法树 `Expression` AST（附“策略+配置”劝退边界） |

## 运行本模块测试

```bash
mvn -B -pl 03-behavioral test
```
