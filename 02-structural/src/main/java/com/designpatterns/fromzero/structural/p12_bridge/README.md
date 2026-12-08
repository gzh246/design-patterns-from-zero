# #12 | 桥接模式：支付模式 × 支付渠道，把乘法拆成加法

## 1. 线上事故 / 痛点现场

支付模块同时存在**两个独立变化维度**：
- **维度 A（支付模式）**：即时支付、分期支付、预授权支付……
- **维度 B（支付渠道）**：支付宝、微信支付、银联……

用继承硬扛，3 种模式 × 2 个渠道就要写 6 个交叉子类（`InstantAlipay`、`InstallmentWechat`、`PreAuthAlipay`……）。下周再接入银联，得连着补 3 个类；再加一个“刷脸支付”，又得为每个渠道补一排类——类数量按 **M × N** 乘法爆炸。

## 2. Before 反例与测试锚点

- `before.LegacyPaymentRouter` + 6 个交叉组合子类：缺少任意组合（如 `INSTANT:UNIONPAY` 或 `FACE_SCAN:ALIPAY`）就会抛出 `UnsupportedOperationException`。
- 测试锚点：`BridgePatternTest#before_inheritanceCouplesModeAndChannelIntoMxNExplosion` 复现 M×N 继承树无法独立扩展的僵局。

## 3. After 重构设计 & Mermaid 结构图

用组合架一座“桥”，把乘法拆成 **M + N** 加法：
- **渠道线**：`after.PayChannel`（`AlipayChannel`、`WechatChannel`）只管底层划款，不管模式。
- **模式线**：`after.Payment`（`InstantPayment`、`InstallmentPayment`、`PreAuthPayment`）内部持有 `protected final PayChannel channel`（这就是那座桥）。

```mermaid
classDiagram
    class Payment {
        <<abstract>>
        #channel: PayChannel
        +pay(orderId: String, amount: double)* List~String~
    }
    class InstantPayment {
        +pay(orderId: String, amount: double) List~String~
    }
    class InstallmentPayment {
        +pay(orderId: String, amount: double) List~String~
    }
    class PreAuthPayment {
        +pay(orderId: String, amount: double) List~String~
    }
    class PayChannel {
        <<interface>>
        +channelCode() String
        +transfer(orderId: String, amount: double) String
    }
    class AlipayChannel {
        +channelCode() String
        +transfer(orderId: String, amount: double) String
    }
    class WechatChannel {
        +channelCode() String
        +transfer(orderId: String, amount: double) String
    }

    Payment <|-- InstantPayment
    Payment <|-- InstallmentPayment
    Payment <|-- PreAuthPayment
    Payment o--> PayChannel : bridge
    PayChannel <|.. AlipayChannel
    PayChannel <|.. WechatChannel
```

- 验证测试：`BridgePatternTest#after_addingNewChannelAndNewModeRequiresOnlyMPlusNClasses` 在测试中新增 `UnionPayChannel`（+1 类）和 `FaceScanPayment`（+1 类），零改动即刻与所有已有模式、渠道自由组合。

## 4. 何时别用 / 避坑红线

- **只有 1 个维度在变时别硬架桥**：如果只有支付渠道在变、模式永远只有“即时”一种，一条接口线足够，硬拆两条线属于过度设计。
- **与抽象工厂、装饰器的区别**：抽象工厂管“成套创建”；装饰器在“同一维度”叠功能；桥接解耦“两个独立变化的维度”。

## 5. 完整故事与老陈对话入口

想看“乘法表塌掉”以及家里“遥控器 × 电视品牌”的生活化对照，请阅读公众号 **「我爱吃薯条111」** 系列文章：  
→ **[`#12 | 桥接模式：把"乘法"拆成"加法"`](https://mp.weixin.qq.com/s/5-uNJuUwO6wkohe2wb_scQ)**（见 [全系列篇目索引](../../../../../../../../../docs/ARTICLE_MAPPING.md)）

## 推荐 4 步精读顺序

1. **看 M×N 类爆炸反例**：打开 [`before/LegacyPaymentRouter.java`](before/LegacyPaymentRouter.java) 与 [`before/InstantAlipay.java`](before/InstantAlipay.java)，感受“支付模式 × 支付渠道”靠继承硬拼时每加一维都要补一整排子类的痛点。
2. **看桥接枢纽两条独立线**：对照 [`after/Payment.java`](after/Payment.java) 与 [`after/PayChannel.java`](after/PayChannel.java)，重点盯住 `protected final PayChannel channel` 这根“桥”如何把继承乘法拆成组合加法。
3. **看模式与渠道各自演进**：阅读 [`after/InstallmentPayment.java`](after/InstallmentPayment.java)、[`after/PreAuthPayment.java`](after/PreAuthPayment.java) 和 [`after/AlipayChannel.java`](after/AlipayChannel.java)，看清模式只管流程、渠道只管划款的分工边界。
4. **跑对比测试验证**：阅读 [`BridgePatternTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/structural/p12_bridge/BridgePatternTest.java) 并执行单跑命令验证自由组合与 M+N 独立扩展：
   ```bash
   mvn -B -pl 02-structural test -Dtest=BridgePatternTest
   ```

## 合上代码自检一问

> 怎么一眼判断一个需求该架桥接，还是普通接口就够了？假如你们系统以后只打算不断接新支付渠道（支付宝/微信/银联），但支付模式永远只有“即时支付”一种，硬拆 `Payment` 和 `PayChannel` 两条继承线值不值？
