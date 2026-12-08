# #06 建造者模式：16 参数 Order 构造函数传反致超卖

## 1. 线上事故现场

线上订单系统发生两起典型惨案：
1. **两个 `int` 传反致超卖**：16 个参数的 `Order` 全参构造函数里，相邻两个 `int` 参数把 `stock`（实际库存 `5`）和 `productId`（商品编号 `90012`）调了个个儿，编译器全程不报错，系统以为还有 9 万多件库存，一晚上超卖几百单；
2. **两个 `String` 传反致错发**：`phone` 和 `address` 传反，仓库对着 `"13800138000号"` 无法发货。

换成 JavaBean `setter` 后又引出两个新病：**创建过程存在“半成品”窗口**（漏设必填项直到下游才炸），以及**成品可被下游代码随意篡改**。

## 2. Before 反例与测试锚点

- `before.TelescopicOrder`：16 参数构造函数，`productId`/`stock`、`phone`/`address` 相邻且同类型，极易静默传反（`allowsCheckoutByMistakenStock()` 放行 `quantity=100` 超卖）。
- `before.MutableSetterOrder`：支持先 `new` 后逐个 `set`，允许在缺失 `items` 等必填项时产出半成品，且列表可被外部中途篡改。
- 验证测试 `BuilderTest#before_telescopic16ArgConstructorSilentlySwapsStockAndProductIdCausingOversell`、`before_setterPatternAllowsHalfBakedAndMutableOrder`。

## 3. After 重构设计

- `after.Order` + `after.Order.Builder`：
  - **命名链式设置**：`productId(...)`、`stock(...)`、`phone(...)`、`address(...)` 字段名显式可见，不可能再传反；
  - **`build()` 统一质检关**：缺失必填项、库存不足（`quantity > stock`）、开票未填抬头等一律抛出 `IllegalArgumentException`，不合法的订单根本造不出来；
  - **成品不可变**：`Order` 构造函数私有，所有字段 `final`，`items` 经 `List.copyOf` 防御性冻结，防止下游乱改。

## 4. 何时别用 / 避坑红线

- **参数少且全部必填时别硬套 Builder**：只有 2~3 个必填字段的类直接用构造函数（或 Java `record`）最清晰，强加内部 Builder 类纯属多余代码。
- **需要经典 `Director` 的边界**：日常自由拼装可选项不需要 `Director`；只有“同一套固定构建步骤配方要反复配不同实现产出不同产品”（如把同一份数据导出成 HTML / Markdown / PDF）才值得引入 `Director`。

## 5. 完整故事与老陈对话入口

想看老陈自曝当年 16 参数构造函数超卖被骂一小时、以及为何实战常省略 `Director` 的完整对话，请阅读公众号 **「我爱吃薯条111」**：
- [`#06 | 建造者模式：当构造函数长到你不敢看`](https://mp.weixin.qq.com/s/zUdHjpWFvctCPRrus5C2WQ)

## 推荐 4 步精读顺序

1. **先看两种反例怎么踩坑**：读 [`before/TelescopicOrder.java`](before/TelescopicOrder.java)（看 16 个参数里 `int/int` 和 `String/String` 紧挨着多容易传反）和 [`before/MutableSetterOrder.java`](before/MutableSetterOrder.java)（看 `setter` 留下的半成品与事后篡改口子）。
2. **再看 Builder 如何把“草稿”和“成品”拆开**：读 [`after/Order.java`](after/Order.java)，重点盯住三处设计——全 `final` 不可变成品、命名链式 `Builder`、以及 `build()` 集中质检关（尤其跨字段联动校验）。
3. **对照单测看质检关与防篡改**：读 [`BuilderTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/creational/p06_builder/BuilderTest.java)，对比 Before 静默超卖和 After 在 `build()` 直接拦截的差别。
4. **亲手单跑一遍测试**：
   ```bash
   mvn -B -pl 01-creational test -Dtest=BuilderTest
   ```

## 合上代码自检一问

> 很多项目会直接加 Lombok `@Builder` 来生成建造者，但如果你把 `needInvoice=true` 时 `invoiceTitle` 不能为空这类**跨字段联动校验**丢给了调用方自己记，而不在 `build()` 里把关，这个 `@Builder` 跟普通的 `setter` 相比还差了哪最关键的一步？
