# #01 开篇：为什么你写的代码总是改不动？

## 1. 线上事故 / 痛点现场

接手一个经过四五个实习生和同事之手的支付模块：主类膨胀到 1,600 行，核心方法 400 行，堆了 47 个 `if-else`——支付宝一段、微信一段、银联一段、花呗一段，还夹着两年前注释写着 `"先这样，后面再优化"` 的临时逻辑。

现在产品提了个看似很小的需求：**加一个“先用后付”**。评估下来要改 8 个方法，改完还得把原有四种支付全部回归测试一遍，因为谁也不知道删掉或动了哪一行会把老渠道搞挂。

## 2. Before 反例与测试锚点

- `before.MonolithicPaymentProcessor`：把参数校验、订单创建、渠道分支判断（`if ("ALIPAY") ... else if ("WECHAT") ...`）、回调日志全部硬编码在同一个方法里。
- 验证测试 `OpeningPaymentTest#before_addingPayLaterRequiresModifyingMonolithAndFailsByDefault`：在不修改 `MonolithicPaymentProcessor` 源码的情况下，传入 `"PAY_LATER"` 直接失败（抛出 `UnsupportedOperationException`）。

## 3. After 重构设计

把“会变的”和“不变的”拆开：
- **不变的骨架**：`after.PaymentProcessor#pay` 定义固定流程（校验参数 → 创建支付单 → 执行渠道扣款 → 处理回调 → 更新状态）。
- **会变的渠道**：`after.PaymentMethod` 接口隔离具体支付方式，每种渠道一个独立类（`AlipayMethod`、`WechatPayMethod`、`UnionPayMethod`、`HuabeiMethod`）。
- 新增“先用后付”时，只需新增一个实现 `PaymentMethod` 的类并注册，原有处理器与老渠道代码**一行不动**（见 `OpeningPaymentTest#after_addingPayLaterRequiresZeroEditsToExistingProcessorOrChannels`）。

## 4. 何时别用 / 避坑红线

- **别拿着锤子找钉子**：如果业务上某个开关只有两个固定枚举且确定不会扩展，不要把 30 行清晰代码硬拆成 150 行的“策略 + 工厂 + 模板”体系。
- 本篇留下的支付重构伏笔，会在 [`p15_strategy`](../../../../../../../../../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p15_strategy/README.md)、[`p16_template_method`](../../../../../../../../../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p16_template_method/README.md) 与 [`p17_observer`](../../../../../../../../../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p17_observer/README.md) 中正式展开。

## 5. 完整故事与原文入口

想看完整第一人称重构心路、23 种模式全景地图以及 UML 五种线速览，请读公众号 **「我爱吃薯条111」** 原文：  
→ [`#01 | 开篇：为什么你写的代码总是改不动？`](https://mp.weixin.qq.com/s/euMaK763fUUHYIzTPtRXHg)

## 推荐 4 步精读顺序

1. **先看反例怎么卡死**：读 [`before/MonolithicPaymentProcessor.java`](before/MonolithicPaymentProcessor.java)，重点看那串 `if-else` 如何把新增渠道与历史 VIP 特殊补丁绑在一起。
2. **再看怎么拆开变化**：读 [`after/PaymentMethod.java`](after/PaymentMethod.java) 和 [`after/PaymentProcessor.java`](after/PaymentProcessor.java)，体会 `final pay()` 锁死流程骨架、`Map` 注册表消除 `if-else` 的思路（顺便认识一下 [`after/PaymentRequest.java`](after/PaymentRequest.java) 里的 Java `record`）。
3. **对照单测看“零改动扩展”**：读 [`OpeningPaymentTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/principles/p01_opening/OpeningPaymentTest.java)，对比 Before 报错和 After 只靠 `register(payLater)` 就跑通的差异。
4. **亲手单跑一遍测试**：
   ```bash
   mvn -B -pl 00-design-principles test -Dtest=OpeningPaymentTest
   ```

## 合上代码自检一问

> 如果下周产品让你把“退款通知”也接进来——目前只有短信，未来可能加站内信、企微机器人，你会第一天就把 20 行代码拆成 6 个类，还是等什么信号出现再开始“隔离变化”？
