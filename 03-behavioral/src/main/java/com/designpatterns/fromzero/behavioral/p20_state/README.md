# #20 状态模式：让对象自己管好“我现在能干嘛”

## 1. 线上事故 / 痛点现场

凌晨一点告警响了：有订单**还没支付却进了发货队列**！顺着调用链查到根因——上次加“退款中”状态时，有人漏改了 `ship()` 里的一个 `if-else` 分支，导致“待支付”订单直接溜进了发货流程。更隐蔽的是，老陈当年还踩过用字符串存状态把 `"已支付"` 误写成 `"己支付"`、编译器不报错导致状态机静默失效的坑。

## 2. Before 反例与测试锚点

- `before.StringStatusOrder`：用 `String` 存状态，且各方法散落状态分支。
- 测试锚点 `OrderStateTest#before_stringStatusAllowsUnpaidShipmentAndSilentTypo`：
  1. 未支付的 `StringStatusOrder` 直接调用 `ship()` 竟然流转成 `"已发货"`；
  2. 调用 `pay()` 后状态被误写成 `"己支付"`，导致 `isStandardPaid()`（校验 `"已支付"`）返回 `false`。

## 3. After 重构设计 & Mermaid 状态机图

- **状态接口**：`after.OrderState` 统一声明 `pay`、`ship`、`cancel`。
- **独立状态类**：`UnpaidState`、`PaidState`、`ShippedState`、`CancelledState` 各自管好当前状态下允许的操作与下一跳流转（`UnpaidState#ship` 直接抛出 `IllegalStateException`）。
- **干净的上下文**：`after.OrderContext` 只持有当前 `OrderState`，把所有调用委托出去。

```mermaid
stateDiagram-v2
    [*] --> UnpaidState: 创建订单
    UnpaidState --> PaidState: pay()
    UnpaidState --> CancelledState: cancel()
    PaidState --> ShippedState: ship()
    PaidState --> CancelledState: cancel()
    ShippedState --> [*]
    CancelledState --> [*]
```

## 4. 何时别用 / 避坑红线

- **只有 2~3 个简单状态且行为很少时别硬拆**：几个 `enum` + `switch` 可能更直观。
- **状态转换分散在各状态类中**：状态非常多时想看清全貌要看多个类；复杂工作流可考虑集中式状态机配置。
- **双胞胎对照**：状态模式是状态自驱动转换（知道下一跳是谁）；策略模式是外部切换互不相识的算法（见 `04-synthesis-labs/lab01_strategy_vs_state`）。

## 5. 完整故事与原文入口

想看凌晨一点发货告警、`"已支付"` vs `"己支付"` 老陈血泪史，以及“策略 vs 状态”伏笔，请读公众号 **「我爱吃薯条111」** 原文：  
→ **[`#20 | 状态模式：让对象自己管好"我现在能干嘛"`](https://mp.weixin.qq.com/s/uETq1emFHPtufL9nGIE4Ew)**

## 推荐 4 步精读顺序

1. **先看反面教材，亲眼见识字符串状态的双坑**：读 [`before/StringStatusOrder.java`](before/StringStatusOrder.java)，看 `"己支付"` 错别字和漏改 `ship()` 分支是如何一起闯祸的。
2. **再看上下文如何完全收口委托**：读 [`after/OrderContext.java`](after/OrderContext.java) 和 [`after/OrderState.java`](after/OrderState.java)，留意 `setState(...)` 为何只允许包内状态对象调用。
3. **重点看状态对象如何管死“允许流转 + 非法拦截”**：对照 [`after/UnpaidState.java`](after/UnpaidState.java) 和 [`after/PaidState.java`](after/PaidState.java)，看每个状态如何自己驱动下一跳并直接抛异常挡住非法动作。
4. **运行单测验证整条生命周期防线**：读 [`OrderStateTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/behavioral/p20_state/OrderStateTest.java)，并执行单跑命令：
   ```bash
   mvn -B -pl 03-behavioral test -Dtest=OrderStateTest
   ```

## 合上代码自检一问

如果下周需求在订单里新加一个“退款中”状态，你是担心漏改散落在七八个方法里的 `if-else` 把未支付订单放去发货，还是只需新增一个状态类把当前允许与禁止的动作写在一处？
