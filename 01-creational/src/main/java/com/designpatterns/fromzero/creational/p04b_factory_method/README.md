# #04（下）工厂方法：当简单工厂撞上开闭原则

## 1. 线上事故 / 痛点现场

简单工厂上线没多久，海外业务需求砸了过来：首批就要接 PayPal、Stripe、ApplePay、GooglePay 四种渠道，而且后续还会陆续新增。国内支付与海外支付还是两拨人并行开发，每加一个渠道都得去改同一个 `PaymentFactory.create(...)` 的 `if-else`——代码冲突打架不说，改坏现有国内支付分支就是生产事故。

## 2. Before 反例与测试锚点

- `before.RigidSimpleFactory`：只硬编码了 `alipay` / `wechat` / `unionpay`，不打开修改这个类的核心 `if-else` 分支就无法接入任何新渠道。
- 验证测试 `FactoryMethodTest#before_rigidSimpleFactoryCannotExtendWithoutModifyingExistingCode`：传入 `"digital_rmb"` 或 `"paypal"` 直接抛出 `IllegalArgumentException`。

## 3. After 重构设计

把“怎么造对象”本身也抽成一份合同：
- **`after.PayFactory`**：工厂接口，不接收 `payType` 参数，每个专属工厂只负责造一种 `PayService`。
- **`after.AlipayFactory` / `WechatFactory` / `UnionPayFactory`**：原有工厂各司其职、互不干扰。
- **`after.DigitalRmbPayService` + `after.DigitalRmbFactory`**：上线数字人民币时只需**新增**这组服务与工厂并注册到 `after.PaymentDispatcher`，原有三个工厂与调度逻辑**一行不动**（测试中也演示了测试局部新增 `PayPalFactory` 零改动扩展）。

## 4. 何时别用 / 避坑红线

- **类数量翻倍是实实在在的成本**：每加一个产品就要配一个专属工厂类；如果类型只有 2~3 种且几乎不会变（例如固定状态、星期几），强行上工厂方法就是过度设计，用简单工厂即可。
- **工厂方法不管“成套搭配”**：一个工厂只造一个产品，一旦需要“按钮 + 输入框 + 弹窗必须同一套主题”，就轮到 [`p05_abstract_factory`](../p05_abstract_factory/README.md) 上场。

## 5. 完整故事与老陈对话入口

想看老陈如何拆解“修改老代码 vs 新增类”、以及“Map 登记表 + Spring 自动收集 Bean”的完整对话，请阅读公众号 **「我爱吃薯条111」**：
- [`#04（下）| 工厂方法：当简单工厂撞上开闭原则`](https://mp.weixin.qq.com/s/a4ePNuNq3PfZ7Nebaz2jow)

## 推荐 4 步精读顺序

1. **先看简单工厂卡在哪**：读 [`before/RigidSimpleFactory.java`](before/RigidSimpleFactory.java)，感受每加一个海外渠道都要回头修改同一个 `if-else` 的痛点。
2. **再看专属工厂 + 注册表怎么拆开**：读 [`after/PayFactory.java`](after/PayFactory.java)、[`after/DigitalRmbFactory.java`](after/DigitalRmbFactory.java) 与 [`after/PaymentDispatcher.java`](after/PaymentDispatcher.java)，体会“一个渠道一个专属工厂 + Map 登记表”如何彻底消灭中心 `if-else`。
3. **对照单测看“零改老代码扩展海外渠道”**：读 [`FactoryMethodTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/creational/p04b_factory_method/FactoryMethodTest.java)，看数字人民币和临时 PayPal 渠道如何只靠新增工厂与注册就跑通。
4. **亲手单跑一遍测试**：
   ```bash
   mvn -B -pl 01-creational test -Dtest=FactoryMethodTest
   ```

## 合上代码自检一问

> 有人质疑：“工厂方法最后还不是要有一个 `Map` 去登记每个 `PayFactory`，这跟简单工厂里写 `if-else` 有啥本质区别？”如果是你在 Spring 项目里做 Code Review，你会怎么回答这个问题？
