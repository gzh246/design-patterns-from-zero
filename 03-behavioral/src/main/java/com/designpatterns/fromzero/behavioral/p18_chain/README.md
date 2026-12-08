# #18 责任链模式：把一道道关卡，串成一条流水线

## 1. 线上事故 / 痛点现场

用户点击“提交订单”前要依次过五道关：登录校验 → 收货地址 → 库存检查 → 限购校验 → 风控检查，全部通过才创建订单。

五道关全用 `if` 级联写死在 `submitOrder` 里后：想新增“实名认证关”、把风控提到最前面先拦羊毛党、或者在内部测试单/秒杀场景跳过限购关，全都要去动核心下单方法，且其它下单入口只能复制粘贴同一堆 `if`。

## 2. Before 反例与测试锚点

- `before.MonolithicOrderSubmitter#submitOrder`：五道关与创建订单逻辑焊死在同一个方法里。
- 测试锚点 `ChainOfResponsibilityTest#before_monolithicSubmitterCannotInsertOrReorderGates`：在不改核心方法的前提下，尝试启用新增校验关（如实名认证）直接抛出 `UnsupportedOperationException`。

## 3. After 重构设计 & Mermaid 流程图

- **统一节点基类**：`after.OrderHandler` 持有 `next`，子类在 `handle(OrderRequest)` 中各司其职；失败立刻**短路返回**，通过则调 `handleNext(OrderRequest)` 传给下一关，链尾放行执行创建订单。
- **五道独立节点**：`LoginHandler` → `AddressHandler` → `StockHandler` → `LimitHandler` → `RiskHandler`，支持任意重排、增删或按业务场景拼装不同链条（见 `ChainOfResponsibilityTest#after_chainShortCircuitsSupportsReorderingAndExtension`）。

```mermaid
flowchart LR
    Req([OrderRequest]) --> Login[LoginHandler]
    Login -->|通过| Addr[AddressHandler]
    Login -->|失败| Fail1([短路拦截: 请先登录])
    Addr -->|通过| Stock[StockHandler]
    Addr -->|失败| Fail2([短路拦截: 请填写收货地址])
    Stock -->|通过| Limit[LimitHandler]
    Stock -->|失败| Fail3([短路拦截: 商品库存不足])
    Limit -->|通过| Risk[RiskHandler]
    Limit -->|失败| Fail4([短路拦截: 超出限购数量])
    Risk -->|通过| Create([CREATE_ORDER: 下单成功])
    Risk -->|失败| Fail5([短路拦截: 交易存在风险])
```

## 4. 何时别用 / 避坑红线

- **别把链条串得又长又隐蔽**：链上挂二三十个节点且没有清晰 trace/日志时，一旦被拦截极难排查。
- **固定不变的两三步校验直接写 `if` 更清晰**。
- **同起点不同约束**：观察者是“广播给独立听众、互不拦停”；责任链是“按序串行、任一环可短路终止”；Pipeline 是“必走完全部节点加工数据”；Saga 是“失败需反向补偿回滚”（详见 `04-synthesis-labs/lab03_constraint_architectures`）。

## 5. 完整故事与原文入口

想看老陈讲“同一段支付后任务，约束一变、架构从观察者→责任链→管道→Saga 大不同”的完整推演，请读公众号 **「我爱吃薯条111」** 原文：  
→ **[`#18 | 责任链模式：把一道道关卡，串成一条流水线`](https://mp.weixin.qq.com/s/9PXleMlcV6MzvjXDKROPLg)**

## 推荐 4 步精读顺序

1. **先看反面教材，看懂五道 `if` 焊死有多僵硬**：读 [`before/MonolithicOrderSubmitter.java`](before/MonolithicOrderSubmitter.java)，看为什么想插关、调序或跳过限购都不得不大动干戈。
2. **再看责任链基类的接力与链尾收口**：精读 [`after/OrderHandler.java`](after/OrderHandler.java)，搞清 `next` 指针、`link(...)` 串链和 `handleNext(...)` 链尾放行。
3. **打开任意两道具体关卡看清核心二岔路**：读 [`after/LoginHandler.java`](after/LoginHandler.java) 和 [`after/StockHandler.java`](after/StockHandler.java)，体会“不通过直接短路返回、通过交给下一关”。
4. **运行单测亲眼验证短路拦截与秒杀链重排**：读 [`ChainOfResponsibilityTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/behavioral/p18_chain/ChainOfResponsibilityTest.java)，并执行单跑命令：
   ```bash
   mvn -B -pl 03-behavioral test -Dtest=ChainOfResponsibilityTest
   ```

## 合上代码自检一问

如果秒杀活动要把“风控校验”提到第一关先挡掉黄牛、同时对内部压测单跳过“限购关”，你现在的校验代码能靠重新组装链条搞定，还是得在原方法里再套一层 `if (isSeckill)`？
