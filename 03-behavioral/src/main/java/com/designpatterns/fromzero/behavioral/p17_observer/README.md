# #17 观察者模式：你只管广播，谁关心谁自己听

## 1. 线上事故 / 痛点现场

订单支付成功后要做的事越来越多：扣库存、发通知、加积分、记日志；后来又要加给推荐人返佣、大数据风控打标、发券……

如果全写死在 `Order.paySuccess()` 里，订单核心类会被迫认识一大堆下游服务，每次加减动作都要改订单核心代码，任何一个下游改签名都可能把主链路牵连挂掉。

## 2. Before 反例与测试锚点

- `before.MonolithicOrder#paySuccess`：将扣库存、发通知、加积分、记日志硬编码在一起，不支持运行时动态增减订阅者。
- 测试锚点 `ObserverOrderTest#before_monolithicOrderCannotAttachDynamicObservers`：试图动态挂接新的扩展动作时直接抛出 `UnsupportedOperationException`。

## 3. After 重构设计

- **事件载体与统一听众契约**：`after.OrderPaidEvent` 封装支付成功事件，`after.OrderObserver` 定义统一回调 `onPaySuccess(OrderPaidEvent)`。
- **事件总线与动态订阅**：`after.OrderEventBus` 维护观察者名单，支持 `subscribe(...)` / `unsubscribe(...)`；`Order#paySuccess` 只更新状态并调用总线广播，完全不依赖任何具体观察者。
- **独立观察者**：`InventoryObserver`、`NotifyObserver`、`PointsObserver`、`LogObserver` 各自独立响应，新增返佣观察者无需改动 `Order` 或总线（见 `ObserverOrderTest#after_eventBusSupportsDynamicSubscriptionAndRemoval`）。

## 4. 何时别用 / 避坑红线

- **动作之间有强先后或数据依赖时别硬用**：观察者假设听众彼此独立；一旦前一步失败必须拦停后续、或后一步要依赖前一步结果，请改用责任链或管道（详见 `#18` 与 `04-synthesis-labs/lab03_constraint_architectures`）。
- **防止“事件套事件”连锁反应**：过深的隐式广播会让调用链极难排查；生产环境高耗时观察者应异步化（MQ）避免阻塞主流程。

## 5. 完整故事与原文入口

想看关于“同步 vs 异步”坑与观察者边界（为什么它和责任链不是一回事）的完整对话，请读公众号 **「我爱吃薯条111」** 原文：  
→ **[`#17 | 观察者模式：你只管广播，谁关心谁自己听`](https://mp.weixin.qq.com/s/Ebb_dpOxa-rpziOdIg3UyA)**

## 推荐 4 步精读顺序

1. **先看耦合现场，理解主链路为什么越长越肥**：读 [`before/MonolithicOrder.java`](before/MonolithicOrder.java)，看下游动作全写死在 `paySuccess` 里后如何彻底丧失动态扩展能力。
2. **再看抽象契约与事件载体**：读 [`after/OrderObserver.java`](after/OrderObserver.java) 和 [`after/OrderPaidEvent.java`](after/OrderPaidEvent.java)，明白发布者只认抽象接口而不认具体业务方。
3. **重点看事件总线与订单主体的解耦协作**：依次读 [`after/OrderEventBus.java`](after/OrderEventBus.java)（留意动态订阅扩展点与失败隔离注释）和 [`after/Order.java`](after/Order.java)。
4. **运行单测亲手验证动态订阅与退订**：读 [`ObserverOrderTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/behavioral/p17_observer/ObserverOrderTest.java)，并执行单跑命令：
   ```bash
   mvn -B -pl 03-behavioral test -Dtest=ObserverOrderTest
   ```

## 合上代码自检一问

支付成功后的“发短信通知”如果突然超时报错了，它应不应该把“扣库存”或者整个支付主链路一起拖死——你选观察者广播时，想好同步失败隔离和异步解耦的边界了吗？
