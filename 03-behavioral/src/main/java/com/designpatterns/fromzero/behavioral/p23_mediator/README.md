# #23 中介者模式：别让大家互相勾搭，让他们都找“中间人”

## 1. 线上事故 / 痛点现场

下单页上优惠券、收货地址、运费、总价、可用积分、提交按钮六个控件互相直接调用，关系网密得像蜘蛛网。

一次选优惠券的联动里，优惠券控件在总价尚未更新前就先通知了积分控件，又触发了提交按钮的错误分支——结果用户选了一张 30 元优惠券，**应付总价变成 80 元，可用积分却还停在 110，提交按钮甚至被莫名禁用**。

## 2. Before 反例与测试锚点

- `before.TangledCheckoutPage`：控件间直接持有彼此引用并网状互相调用。
- 测试锚点 `MediatorCheckoutTest#before_meshCouplingLeavesPointsAndSubmitInconsistent`：选中 30 元优惠券后，应付总价变成 `80.0`，但积分停留在旧值 `110` 且提交按钮被错误置为 `false`。

## 3. After 重构设计

- **中介者接口与控件基类**：`after.Mediator` 定义 `changed(PageComponent source)`；`after.PageComponent` 只持有 `Mediator`，控件之间零直接引用。
- **星型协调中心**：`after.OrderPageMediator` 统一接管 `CouponComponent`、`AddressComponent`、`ShippingComponent`、`PriceComponent`、`PointsComponent`、`SubmitButtonComponent`，按固定顺序完成“重算运费 → 重算总价 → 刷新积分 → 更新按钮状态”（见 `MediatorCheckoutTest#after_mediatorKeepsAllComponentsConsistent`）。

## 4. 何时别用 / 避坑红线

- **别把中介者养肥成“上帝类”**：中介者只是把“分散的复杂”变成“集中的复杂”；若联动逻辑过于庞大，应按子域拆分成多个独立中介者或配合领域事件。
- **对比观察者模式**：观察者是“一对多单向广播，听众彼此不管”；中介者是“多对多双向协调调度”。

## 5. 完整故事与原文入口

想看老陈讲“前公司改手续费带崩发短信”惨案以及“蜘蛛网塌成一颗星”的完整图景，请读公众号 **「我爱吃薯条111」** 原文：  
→ **[`#23 | 中介者模式：别让大家互相勾搭，让他们都找"中间人"`](https://mp.weixin.qq.com/s/aJsgBml1tVWXqDHS1yOOIQ)**

## 推荐 4 步精读顺序

1. **先看反面教材，看清网状调用为什么会乱序打架**：读 [`before/TangledCheckoutPage.java`](before/TangledCheckoutPage.java)，重点看 `CouponWidget#selectCoupon` 里“先按旧价刷积分、后扣券、再误禁用按钮”的事故链。
2. **跨过第一道新手卡点——看懂反向绑定与上报**：精读 [`after/PageComponent.java`](after/PageComponent.java) 和 [`after/AddressComponent.java`](after/AddressComponent.java)，搞懂为什么要由中介者反向调用 `setMediator(this)`，以及 `notifyChanged()` 里传 `this` 到底传了什么。
3. **跨过第二道新手卡点——看清星型统一调度顺序**：精读 [`after/OrderPageMediator.java`](after/OrderPageMediator.java)，逐行跟着构造器 6 次 `setMediator(this)` 和 `changed(PageComponent source)` 里的 `if (source == address)` 分发链走一遍。
4. **运行单测亲眼验证六大控件全程强一致**：读 [`MediatorCheckoutTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/behavioral/p23_mediator/MediatorCheckoutTest.java)，并执行单跑命令：
   ```bash
   mvn -B -pl 03-behavioral test -Dtest=MediatorCheckoutTest
   ```

## 合上代码自检一问

如果明天产品要在下单页再加一个“VIP 会员折扣”勾选框，同时联动运费免邮、实付总价、积分和提交按钮，你是打算去改 5 个既有控件让它们互相持有引用，还是只需把新控件注册进中介者并在一处排好联动顺序？
