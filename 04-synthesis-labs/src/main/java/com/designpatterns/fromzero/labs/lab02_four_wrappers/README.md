# Lab 02：四个“包一层”的模式对比与嵌套实战

> 对应公众号 **[`#26（上）| 四个"包一层"的模式对比`](https://mp.weixin.qq.com/s/YWPR1uBLY9amlsC5gTpB7Q)** 与 **[`#26（下）| 组合、抉择与误用边界`](https://mp.weixin.qq.com/s/1y_HRRzOvYGpzD97FpO8aw)**

## 1. 四个动词：靠意图区分，而不是靠长相

| 模式 | 包这一层的动词 | 目标 | 包完接口变没变 | 包几个对象 |
|---|---|---|---|---|
| **适配器（Adapter）** | **翻译** | 为了“能用”（对接第三方接口） | **变了**（`ThirdPartyLogisticsSdk.deliverPackage` → `Shipping.ship`） | 1 个适配目标 |
| **装饰器（Decorator）** | **增强** | 为了“更强”（短信/保价可自由叠多层） | **不变**（仍是 `Shipping`） | 1 个同接口对象 |
| **代理（Proxy）** | **管控** | 为了“可控”（权限门卫/审计，不改业务） | **不变**（仍是 `Shipping`） | 1 个真身 |
| **门面（Facade）** | **简化** | 为了“更简单”（做减法，隐藏多子系统编排） | 收口为统一高层入口 | **一坨**子系统 |

## 2. Mermaid 结构图与“叠罗汉”嵌套拆解（#26 下）

真实系统里，这几个模式常常一层套一层：**最里层适配器翻译第三方 SDK → 中间装饰器叠加短信与保价 → 最外层代理管控权限与审计 → 上层门面统一编排库存、仓库与发货。**

```mermaid
classDiagram
    class Shipping {
        <<interface>>
        +ship(orderId, address, weightKg) String
    }
    class ThirdPartyLogisticsSdk {
        +deliverPackage(destAddress, grams, bizRef) String
    }
    class ShippingAdapter {
        -sdk: ThirdPartyLogisticsSdk
        +ship(orderId, address, weightKg) String
    }
    class ShippingDecorator {
        <<abstract>>
        #delegate: Shipping
    }
    class SmsShippingDecorator {
        +ship(orderId, address, weightKg) String
    }
    class InsuranceShippingDecorator {
        +ship(orderId, address, weightKg) String
    }
    class ShippingProxy {
        -target: Shipping
        +ship(orderId, address, weightKg) String
    }
    class FulfillmentFacade {
        -inventory: InventorySubsystem
        -warehouse: WarehouseSubsystem
        -shipping: Shipping
        +shipOrder(orderId, sku, qty, address, weightKg) String
    }

    Shipping <|.. ShippingAdapter : 翻译
    ShippingAdapter --> ThirdPartyLogisticsSdk
    Shipping <|.. ShippingDecorator : 增强
    ShippingDecorator <|-- SmsShippingDecorator
    ShippingDecorator <|-- InsuranceShippingDecorator
    Shipping <|.. ShippingProxy : 管控
    FulfillmentFacade --> Shipping : 简化编排
```

嵌套调用链的运行顺序（从外到里再回到外）：

```mermaid
flowchart LR
    Caller[调用方] --> Facade[FulfillmentFacade 门面简化]
    Facade --> Proxy[ShippingProxy 代理管控权限]
    Proxy --> Dec2[InsuranceShippingDecorator 保价增强]
    Dec2 --> Dec1[SmsShippingDecorator 短信增强]
    Dec1 --> Adapter[ShippingAdapter 适配器翻译]
    Adapter --> SDK[ThirdPartyLogisticsSdk 第三方真身]
```

## 3. 模糊地带与四大误用红线

1. **加日志用装饰器还是代理？** 看用意：当“可自由组合的新功能”用装饰器；当“访问真身的审计管控且就一层”用代理。
2. **四大误用**：适配器当懒得统一接口的借口、固定两三个功能硬叠五层装饰器、往代理里塞业务逻辑、把门面变成千行“上帝类”。

## 4. 推荐精读步骤

1. **先看公共契约与翻译层**：打开 [`Shipping.java`](Shipping.java) 和 [`ShippingAdapter.java`](adapter/ShippingAdapter.java)，注意适配器包完之后**接口变了**（把 `deliverPackage` 翻译成 `ship`）。
2. **再并排对比“接口不变”的两兄弟**：对照阅读 [`ShippingDecorator.java`](decorator/ShippingDecorator.java)（[`SmsShippingDecorator.java`](decorator/SmsShippingDecorator.java) / [`InsuranceShippingDecorator.java`](decorator/InsuranceShippingDecorator.java)）与 [`ShippingProxy.java`](proxy/ShippingProxy.java)，重点体会“叠能力”与“当门卫”的意图差异。
3. **最后看多子系统收口与叠罗汉组装**：阅读 [`FulfillmentFacade.java`](facade/FulfillmentFacade.java) 和 [`Lab02FourWrappersTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/labs/Lab02FourWrappersTest.java)，单跑本实验测试：
   ```bash
   mvn -B -pl 04-synthesis-labs -Dtest=Lab02FourWrappersTest test
   ```

## 5. 合上代码自检一问

> 装饰器（`ShippingDecorator`）和代理（`ShippingProxy`）在类图上都实现同一个 `Shipping` 接口、内部都持有一个 `Shipping` 引用，**如果需求是“给发货接口加上每分钟最多 100 次的限流保护”**，你应该归类到装饰器还是代理？为什么？

## 6. 完整故事与原文入口

想看“Spring AOP 到底是代理还是装饰器”的完整辨析与老陈金句，请读公众号 **「我爱吃薯条111」** 原文：[`#26（上）| 四个"包一层"的模式对比`](https://mp.weixin.qq.com/s/YWPR1uBLY9amlsC5gTpB7Q) / [`#26（下）| 四个"包一层"的模式对比`](https://mp.weixin.qq.com/s/1y_HRRzOvYGpzD97FpO8aw)。
