# #02 七大设计原则：Code Review 现场与资损暗坑

## 1. 线上事故 / 痛点现场

带三个校招生做 Code Review 时，代码功能都能跑通，但一改需求就牵一发动全身——直到小李让“膨胀券”直接继承了“优惠券”：

> 商品原价 `30.0` 元，膨胀券抵扣 `50.0` 元：`30 - 50 = -20.0`。  
> 下单逻辑默认 `calcPrice` 绝不返回负数，直接调用 `user.deductBalance(-20.0)`——**用户买 30 元商品不但没花钱，账户余额反而从 100.0 涨到了 120.0！**

## 2. Before 反例与测试锚点

本目录按公众号上/下两篇拆分为两个子包，覆盖全部 7 条设计原则：

| 原则 | 子包 | Before 反例类 | 复现的问题 / 事故 |
|---|---|---|---|
| **SRP 单一职责** | `srp_ocp_dip_isp` | `before.UserService` | 用户注册登录、发欢迎邮件、导出 CSV 报表塞进同一类，三种变化原因耦合在一起 |
| **OCP 开闭原则** | `srp_ocp_dip_isp` | `before.CouponCalculator` | `if-else` 硬编码券种，新增“满减券”必须修改核心计算方法 |
| **DIP 依赖倒置** | `srp_ocp_dip_isp` | `before.OrderService` | 直接 `new MySqlOrderDao()`，高层业务死绑底层存储，无法切换内存/测试替身 |
| **ISP 接口隔离** | `srp_ocp_dip_isp` | `before.DataProcessor` | 6 个方法的胖接口迫使只读 API 的 `ApiDataPipeline` 抛 `UnsupportedOperationException` |
| **LSP 里氏替换** | `lsp_lod_carp` | `before.InflationCoupon` | 破坏父类 `Coupon.calcPrice >= 0` 的契约，30 元商品算出 `-20.0` 使余额 `100.0 -> 120.0` |
| **LoD 迪米特法则** | `lsp_lod_carp` | `before.OrderShippingInspector` | `order.getUser().getAddress().getCity().getName()` 四层链式翻口袋 + 暴露可变 `List` |
| **CARP 合成复用** | `lsp_lod_carp` | `before.UserDao extends BaseDao` | 只为复用拿连接方法而继承，把 `BaseDao` 内部池管理方法污染到 `UserDao` 公开 API |

## 3. After 重构设计

- **SRP**：拆出 `UserAccountService`、`EmailService`、`UserReportService`。
- **OCP**：抽象 `CouponStrategy` + `CouponPricingService`，扩展新券只新增实现类。
- **DIP**：`OrderService(OrderDao dao)` 依赖抽象接口，自由切换 `InMemoryOrderDao` 或测试 Mock。
- **ISP**：拆成 `ApiReader`、`DataTransformer` 等小接口，按需组合实现。
- **LSP**：不再让 `InflationCoupon` 继承 `Coupon`，改用统一契约接口 `PriceCalculator` 并各自保证返回值 `>= 0`（`30.0 - 50.0` 保底 `0.0`，余额保持 `100.0`）。
- **LoD**：`Order.getShippingCity()` 封装内部结构，对 `getItems()` 返回不可变副本。
- **CARP**：`UserDao(ConnectionProvider provider)` 用组合替代继承，不暴露无关父类方法。

## 4. 何时别用 / 避坑红线

- **开闭原则**：确定不会变的东西（例如一周七天）不要强行设计扩展点。
- **接口隔离**：如果所有实现类都需要接口里的每个方法，就不要强行拆成单方法碎接口。
- **里氏替换**：不是“怎么写继承”，而是**什么时候不该用继承**——只要子类可能打破父类隐含契约，就改用接口或组合。

## 5. 完整故事与原文入口

七条原则共同指向一句话：**让代码面对变化时改动最小，核心动作永远是“抽象（接口）+ 组合”**。  
完整对话与生活化比方请阅读公众号 **「我爱吃薯条111」**：  
→ [`#02 | 七大设计原则（线上合订版）`](https://mp.weixin.qq.com/s/8hfngOQGpiIwJEb317LvMA)

## 推荐 4 步精读顺序

1. **先看最惨的资损反例（LSP）**：读 [`lsp_lod_carp/before/InflationCoupon.java`](lsp_lod_carp/before/InflationCoupon.java) 和 [`lsp_lod_carp/before/OrderCheckout.java`](lsp_lod_carp/before/OrderCheckout.java)，亲眼看 30 元商品怎么算出 `-20.0` 倒给用户送钱，再对照 [`lsp_lod_carp/after/InflationCoupon.java`](lsp_lod_carp/after/InflationCoupon.java) 的拆雷写法。
2. **顺手扫一遍另外 6 条原则的 Before vs After**：
   - 上半场（SRP/OCP/DIP/ISP）：[`srp_ocp_dip_isp/before/UserService.java`](srp_ocp_dip_isp/before/UserService.java)、[`CouponCalculator.java`](srp_ocp_dip_isp/before/CouponCalculator.java)、[`OrderService.java`](srp_ocp_dip_isp/before/OrderService.java)、[`ApiDataPipeline.java`](srp_ocp_dip_isp/before/ApiDataPipeline.java) 对照 [`srp_ocp_dip_isp/after/OrderService.java`](srp_ocp_dip_isp/after/OrderService.java) 与 [`ApiToMemoryPipeline.java`](srp_ocp_dip_isp/after/ApiToMemoryPipeline.java)。
   - 下半场（LoD/CARP）：[`lsp_lod_carp/before/OrderShippingInspector.java`](lsp_lod_carp/before/OrderShippingInspector.java) 与 [`lsp_lod_carp/before/UserDao.java`](lsp_lod_carp/before/UserDao.java) 对照 [`lsp_lod_carp/after/Order.java`](lsp_lod_carp/after/Order.java) 与 [`lsp_lod_carp/after/UserDao.java`](lsp_lod_carp/after/UserDao.java)。
3. **打开两份对照测试看断言**：读 [`SrpOcpDipIspTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/principles/p02_principles/SrpOcpDipIspTest.java) 和 [`LspLodCarpTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/principles/p02_principles/LspLodCarpTest.java)，逐条对照每个 `before_` 和 `after_` 用例。
4. **亲手单跑全部 7 条原则测试**：
   ```bash
   mvn -B -pl 00-design-principles test -Dtest=SrpOcpDipIspTest,LspLodCarpTest
   ```

## 合上代码自检一问

> 同事写了一个 `VipOrder extends NormalOrder`，为了给 VIP 免运费，他重写了 `calcShippingFee()` 但顺手在里面抛出了 `UnsupportedOperationException("VIP不需要算运费")`——这到底踩了七大原则里的哪一条坑，如果放到生产下单链路里会怎么炸？
