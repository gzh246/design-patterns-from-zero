# #04（上）简单工厂：上线数字人民币漏改创建分支

## 1. 线上事故现场

需求看起来很简单：给支付系统加上“数字人民币”。虽然各种支付方式已经各自拆成了实现 `PayService` 的独立类，但上线第二天客服就转来投诉：**用户用数字人民币付款成功了，申请退款却报错“不支持的支付方式”**。

排查发现：“根据 `payType` 创建对应 `PayService`”的那坨 `if-else`，在项目里被复制粘贴了四份——下单、退款、对账、查状态。上线时只记得改了下单和查状态两处，退款与对账全成了漏改雷区。

## 2. Before 反例与测试锚点

- `before.ScatteredPaymentService`：四个业务方法各自复制了一套 `if ("alipay") ... else if ("wechat") ...` 创建逻辑；`checkout` 与 `queryStatus` 加上了 `"digital_rmb"`，但 `refund` 与 `reconcile` 漏改。
- 验证测试 `SimpleFactoryTest#before_scatteredCreationCausesDigitalRmbRefundFailure`：`"digital_rmb"` 下单成功，但调用 `refund` / `reconcile` 直接抛出 `IllegalArgumentException`。

## 3. After 重构设计

- `after.PaymentFactory#create(String payType)`：把全系统的支付对象创建**收口到唯一静态工厂方法**。
- `after.UnifiedPaymentOperations`：下单、退款、对账、查状态全部只管调用 `PaymentFactory.create(payType)`，真正把**“创建对象”和“使用对象”**两条职责分离；一旦在工厂加上 `"digital_rmb"`，四处操作全部自动生效。

## 4. 何时别用 / 避坑红线

- **简单工厂违背开闭原则（OCP）**：它把“四处改”收敛成“一处改”，但那“一处”每次加新渠道依然要被打开修改（见 `SimpleFactoryTest#after_simpleFactoryStillRequiresEditingFactoryForNewType`）。
- **适用边界**：类型少而稳（比如几年才加一个的固定渠道）用简单工厂最干净；如果类型频繁新增、甚至多团队并行扩展，请看下一篇 [`p04b_factory_method`](../p04b_factory_method/README.md)。

## 5. 完整故事与老陈对话入口

想看热修当晚老陈如何用“收口”一词点醒两个“操心”边界的完整对话，请阅读公众号 **「我爱吃薯条111」**：
- [`#04（上）| 简单工厂：把"创建"和"使用"分开`](https://mp.weixin.qq.com/s/ZDjqFXZy0AszMrMPDqmekg)

## 推荐 4 步精读顺序

1. **先看“四处复制粘贴”怎么漏改**：读 [`before/ScatteredPaymentService.java`](before/ScatteredPaymentService.java)，对比 `checkout` 和 `refund` 里多出/少掉的那一条 `digital_rmb` 分支。
2. **再看怎么把创建收口到一处**：读 [`after/PaymentFactory.java`](after/PaymentFactory.java) 和 [`after/UnifiedPaymentOperations.java`](after/UnifiedPaymentOperations.java)，体会业务层不再出现任何 `new 具体渠道()` 后的清爽感。
3. **打开单测看清边界**：读 [`SimpleFactoryTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/creational/p04a_simple_factory/SimpleFactoryTest.java)，特别留意最后一个用例如何点出简单工厂在新增 `paypal` 时依然撞上开闭原则。
4. **亲手单跑一遍测试**：
   ```bash
   mvn -B -pl 01-creational test -Dtest=SimpleFactoryTest
   ```

## 合上代码自检一问

> 如果你的项目里只有“短信、邮件、站内信”三种通知渠道，而且未来两三年基本固定不会加第四种，团队里有人坚持要为这三种各建一个工厂类、上工厂方法——你会用什么理由说服他先用简单工厂就够了？
