# #09 | 装饰器模式：短信/邮件/推送类爆炸 vs 运行时动态叠加

## 1. 线上事故 / 痛点现场

支付成功后给用户发通知：最早只有 `SmsNotifier`；后来产品加了邮件、App 推送、企业微信、钉钉……还要求运营后台可以任意勾选组合。
把“运行时的勾选组合”写成编译期子类，3 种通知就需要 `2^3 - 1 = 7` 个组合类（`SmsAndEmailNotifier`、`SmsAndEmailAndPushNotifier`……），4 种就翻倍到 15 个——这就是典型的**组合类爆炸**。

## 2. Before 反例与测试锚点

- `before.CombinatoricNotifierSelector` + `SmsAndEmailNotifier` 等：必须预先为每一种组合手写一个类；一旦遇到没写组合类的新渠道或新组合（如加上 `"DINGTALK"`），立刻抛出 `UnsupportedOperationException`。
- 测试锚点：`DecoratorPatternTest#before_combinatoricSubclassesExplodeAndFailOnUnanticipatedCombination` 复现子类组合爆炸的僵化痛点。

## 3. After 重构设计 & Mermaid 结构图

像“穿衣服”一样，把每种通知方式拆成独立的积木：
- 核心组件 `after.SmsNotifier` 与抽象装饰基类 `after.NotifierDecorator` **实现同一个 `Notifier` 接口**；
- `NotifierDecorator` 内部组合持有一个 `Notifier wrapped`；
- 具体装饰器 `EmailDecorator`、`PushDecorator` 在调用 `super.send(message)` 之后追加自己这一层的通知。

```mermaid
classDiagram
    class Notifier {
        <<interface>>
        +send(message: String) void
    }
    class SmsNotifier {
        +send(message: String) void
    }
    class NotifierDecorator {
        <<abstract>>
        #wrapped: Notifier
        +send(message: String) void
    }
    class EmailDecorator {
        +send(message: String) void
    }
    class PushDecorator {
        +send(message: String) void
    }

    Notifier <|.. SmsNotifier
    Notifier <|.. NotifierDecorator
    NotifierDecorator o--> Notifier : wrapped
    NotifierDecorator <|-- EmailDecorator
    NotifierDecorator <|-- PushDecorator
```

- 验证测试：`DecoratorPatternTest#after_decoratorsStackDynamicallyInArbitraryOrder` 展示 `Sms → Email → Push` 与 `Sms → Push → Email` 的任意顺序动态拼装；`after_addingNewChannelDecoratorRequiresZeroEditsToExistingClasses` 证明新增 `DingTalkDecorator` 无需改动任何已有类。

## 4. 何时别用 / 避坑红线

- **套五六层后调试会变绕**：调用栈一层包一层，出 bug 时排查链路变长。如果组合固定就两三种且几乎不变，别为了炫技硬上装饰器。
- **与适配器/代理的区分**：适配器包完**接口变了**；装饰器包完**接口不变、功能变强**且爱叠多层；代理包完**接口不变、功能不变**但控制访问。

## 5. 完整故事与老陈对话入口

想看“穿衣服叠毛衣外套雨衣”的类比与 Java I/O 流（`BufferedInputStream(GZIPInputStream(...))`）源码对照，请阅读公众号 **「我爱吃薯条111」** 系列文章：  
→ **[`#09 | 装饰器模式：不动原代码，给对象层层加料`](https://mp.weixin.qq.com/s/0PmCmHqFVuTR-QoSjuD2Vw)**（见 [全系列篇目索引](../../../../../../../../../docs/ARTICLE_MAPPING.md)）

## 推荐 4 步精读顺序

1. **看类爆炸反例**：打开 [`before/CombinatoricNotifierSelector.java`](before/CombinatoricNotifierSelector.java) 与 [`before/SmsAndEmailAndPushNotifier.java`](before/SmsAndEmailAndPushNotifier.java)，直观感受用继承硬拼 `2^N - 1` 个组合类的僵局。
2. **看套娃核心枢纽**：打开 [`after/Notifier.java`](after/Notifier.java) 与 [`after/NotifierDecorator.java`](after/NotifierDecorator.java)，吃透抽象装饰器“既 `implements Notifier` 又组合持有 `Notifier wrapped`”的双重身份。
3. **看打底层与具体加料层**：依次对照 [`after/SmsNotifier.java`](after/SmsNotifier.java)、[`after/EmailDecorator.java`](after/EmailDecorator.java) 和 [`after/PushDecorator.java`](after/PushDecorator.java)，看清每层如何先 `super.send(message)` 委托内层，再叠加自己的新功能。
4. **跑对比测试验证**：阅读 [`DecoratorPatternTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/structural/p09_decorator/DecoratorPatternTest.java) 并执行单跑命令验证任意顺序叠装与零改动扩展新渠道：
   ```bash
   mvn -B -pl 02-structural test -Dtest=DecoratorPatternTest
   ```

## 合上代码自检一问

> `NotifierDecorator` 为什么既要 `implements Notifier`，又要自己在里面揣着一个 `Notifier wrapped` 字段，少掉其中任意一半会怎么样？把外层的 `EmailDecorator` 和 `PushDecorator` 对调套法，为什么发通知的顺序也会跟着翻转？
