# 02-structural：7 种结构型设计模式实验室

> 对应公众号 **「我爱吃薯条111」** 系列 **`#08`–`#14`**（共 8 篇：含 `#10 上/下` 静态代理与动态代理）。

如果说创建型模式关心“对象怎么造出来”，结构型模式关心的就是：**对象造好之后，怎么把它们拼装、组合到一起，让接口能对接、功能可叠加、访问能受控、调用变简单、多维不爆炸、树形能统一、海量省内存。**

---

## 模块实验一览

| 篇目 | 模式 | 核心事故 / 痛点（Before） | 重构解法（After） | 实验目录 |
|---|---|---|---|---|
| `#08` | **适配器模式** (Adapter) | 顺心达 SDK `SunxindaClient.createDelivery(DeliveryRequest)` 与内部 `Shipping.ship(address, weight)` 接口对不上且改不动 jar 包 | `SunxindaAdapter` 对外实现 `Shipping`，对内持有 `SunxindaClient` 做翻译 | [`p08_adapter`](src/main/java/com/designpatterns/fromzero/structural/p08_adapter/README.md) |
| `#09` | **装饰器模式** (Decorator) | 短信/邮件/推送通知用子类硬拼导致 `2^N - 1` 类爆炸，运行时无法自由叠加 | `NotifierDecorator` 组合 `Notifier`，运行时按任意顺序动态叠加（含 Mermaid 图） | [`p09_decorator`](src/main/java/com/designpatterns/fromzero/structural/p09_decorator/README.md) |
| `#10上/下` | **代理模式** (Proxy) | `OrderServiceImpl` 裸奔无鉴权与审计；手写静态代理每个 Service 都要重复写一遍 | 静态 `OrderServiceProxy` + JDK 动态代理 `AuthLogHandler` 一份门卫逻辑套遍所有接口（含 Mermaid 图） | [`p10_proxy`](src/main/java/com/designpatterns/fromzero/structural/p10_proxy/README.md) |
| `#11` | **门面模式** (Facade) | 下单调用方手动编排库存/优惠/订单/支付/通知 4+ 个子系统，漏一步或乱序就出线上事故 | `OrderFacade.placeOrder(...)` 收口全部子系统编排与顺序校验 | [`p11_facade`](src/main/java/com/designpatterns/fromzero/structural/p11_facade/README.md) |
| `#12` | **桥接模式** (Bridge) | 支付模式（即时/分期/预授权）× 渠道（支付宝/微信）用继承硬拼导致 `M×N` 类爆炸 | `Payment` 持有一座桥 `PayChannel`，拆成 `M+N` 两条独立变化线（含 Mermaid 图） | [`p12_bridge`](src/main/java/com/designpatterns/fromzero/structural/p12_bridge/README.md) |
| `#13` | **组合模式** (Composite) | 把叶子 `Product` 与容器 `Category` 当成两套类型，每次统计都要手动分叉遍历 | 统一接口 `CatalogNode` 让单个商品与嵌套分类树长一个样，递归统计天然成立 | [`p13_composite`](src/main/java/com/designpatterns/fromzero/structural/p13_composite/README.md) |
| `#14` | **享元模式** (Flyweight) | 实时配送地图 10,000+ 订单每个都持有一份图标字节数组，直接撑爆内存 | 拆分内部/外部状态，`IconFactory` 缓存共享 `MarkerIcon` 实例，万级标记仅占少量图标对象 | [`p14_flyweight`](src/main/java/com/designpatterns/fromzero/structural/p14_flyweight/README.md) |

---

## 老陈的“四个包一层”速记口诀

`#08`–`#11` 连续四篇都在“包一层”，区别不在代码长相，而在**意图**：

1. **适配器**：包完**接口变了**——翻译接口，让你**能用**。
2. **装饰器**：包完**接口不变、功能变多**——层层加料，让你**更强**。
3. **代理**：包完**接口不变、功能不变**——设卡看门，让你**可控**。
4. **门面**：包的不是一个对象而是**一坨子系统**——简化入口，让你**更省心**。

---

## 运行本模块测试

```bash
mvn -B -pl 02-structural test
```
