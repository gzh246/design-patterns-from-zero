# #11 | 门面模式：`OrderFacade` 收口下单子系统

## 1. 线上事故 / 痛点现场

一次完整的电商下单，背后要依次协调 4 个子系统：
1. `InventoryService`（锁库存、支付成功后扣减）
2. `PaymentService`（完成扣款）
3. `ShippingService`（仅允许已支付订单创建物流单）
4. `PointsService`（发放积分）

购物车下单、商品详情页“立即购买”、自动续费……每个入口都让调用方自己手动调这 4 个子系统。新人接手一旦记错顺序（支付前先创建物流单）或漏了一步（忘锁库存直接扣减、忘发积分），线上立刻出事故。

## 2. Before 反例与测试锚点

- `before.ManualOrderCaller`：调用方直接编排 4 个子系统，暴露了“支付前先调物流”以及“漏掉锁库存与积分”的典型错误。
- 测试锚点：`FacadePatternTest#before_manualCallerCanMisorderOrMissSubsystemSteps` 复现调用方手动编排子系统导致的乱序崩溃。

## 3. After 重构设计

用门面模式给复杂子系统立一个“前台按钮”：
- `after.OrderFacade` 内部持有库存、支付、物流、积分 4 个子系统，对外只暴露一个极简入口 `placeOrder(...)`；
- 内部严格保证 `lockStock → pay → deductLockedStock → createShipment → grantPoints` 顺序，并在支付失败时自动解锁库存；
- 验证测试：`FacadePatternTest#after_orderFacadeOrchestratesAllFourSubsystemsInExactOrder` 证明调用方一行 `placeOrder(...)` 即可按正确顺序跑完 4 个子系统，且支付异常时库存自动回滚。

## 4. 何时别用 / 避坑红线

- **门面不是什么都塞的“上帝垃圾桶”**：只聚合有内在业务关联的一组子系统，别把无关模块全堆到一个巨型 Facade 里。
- **别用门面封死直连通道**：门面提供的是“默认便捷通道”，高级场景仍可直接调用底层子系统。
- **与“包一层”三兄弟的区别**：适配器、装饰器、代理都包**单个对象**；门面包的是**一整个子系统**，目的是**做减法、简化入口**。

## 5. 完整故事与老陈对话入口

想看“公司前台”比喻、迪米特法则呼应以及 SLF4J / `JdbcTemplate` 解析，请阅读公众号 **「我爱吃薯条111」** 系列文章：  
→ **[`#11 | 门面模式：把一团乱麻，收成一个按钮`](https://mp.weixin.qq.com/s/N4-vJMZ6b3gsQPxByIBKOA)**（见 [全系列篇目索引](../../../../../../../../../docs/ARTICLE_MAPPING.md)）

## 推荐 4 步精读顺序

1. **看手动编排事故现场**：打开 [`before/ManualOrderCaller.java`](before/ManualOrderCaller.java)，对照“未支付先发货导致锁死库存”与“漏锁库存又漏发积分”两类线上翻车写法。
2. **看门面一键收口**：精读 [`after/OrderFacade.java`](after/OrderFacade.java)，顺着 `lockStock → pay（失败自动解锁）→ deductLockedStock → createShipment → grantPoints` 体会门面如何把顺序约束和异常补偿收拢到一处。
3. **看子系统边界**：快速浏览 [`after/InventoryService.java`](after/InventoryService.java) 与 [`after/ShippingService.java`](after/ShippingService.java)，确认门面没有吞掉子系统自身规则，需要时仍可直接调用底层子系统。
4. **跑对比测试验证**：阅读 [`FacadePatternTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/structural/p11_facade/FacadePatternTest.java) 并执行单跑命令验证正常链路与支付失败回滚：
   ```bash
   mvn -B -pl 02-structural test -Dtest=FacadePatternTest
   ```

## 合上代码自检一问

> 如果大家嫌找服务麻烦，顺手把商品上架、退货审核、客服工单全都塞进 `OrderFacade` 里，这个门面会退化成什么灾难？有了 `OrderFacade` 之后，后台运维工具还能直接调用 `InventoryService` 吗？
