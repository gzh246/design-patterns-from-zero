# #24 访问者模式：把“操作”从一堆稳定类里请出去

## 1. 线上事故 / 痛点现场

商品类型非常稳定（实物 `PhysicalProduct`、虚拟 `VirtualProduct`、服务 `ServiceProduct`），但产品天天加新操作：算价、算运费、生成财务报表、导出清单……

如果把方法直接塞进商品类，商品实体越来越肥，且财务/导出逻辑污染了领域对象；如果在外面用一串 `instanceof` 分派，一旦漏写 `ServiceItem` 分支，编译器毫无察觉，线上静默少算钱。

## 2. Before 反例与测试锚点

- `before.NaiveProductOperationService`：用 `if (item instanceof ...)` 级联判断类型，漏掉 `ServiceItem` 导致价格静默返回 `0.0`。
- 测试锚点 `VisitorProductTest#before_instanceofCascadeQuietlySkipsServiceProduct`：对 `ServiceItem("家政保洁", 80.0, 3)` 计算价格，旧实现返回 `0.0` 而非 `240.0`。

## 3. After 重构设计 & Mermaid 双重分派时序图

- **稳定数据结构**：`PhysicalProduct`、`VirtualProduct`、`ServiceProduct` 实现 `Product#accept(ProductVisitor)`，内部只写一句 `visitor.visit(this)`。
- **操作独立成访问者**：`ProductVisitor` 定义三个强类型重载 `visit(...)`；`PriceVisitor`、`ShippingVisitor` 等各自集中一类操作。新增财务报表操作只需新增一个 `ProductVisitor` 实现，**三个商品类一行不改**。

```mermaid
sequenceDiagram
    participant Client
    participant PhysicalProduct as product: PhysicalProduct
    participant PriceVisitor as visitor: PriceVisitor

    Client->>PhysicalProduct: accept(visitor) [第一次分派: 亮明商品类型]
    activate PhysicalProduct
    PhysicalProduct->>PriceVisitor: visit(this) [第二次分派: this 为 PhysicalProduct]
    activate PriceVisitor
    PriceVisitor-->>PhysicalProduct: 累加实物单价
    deactivate PriceVisitor
    deactivate PhysicalProduct
```

> **#24 下篇补充（文件系统复盘与取舍）**：在 `File` / `Folder` 文件树上，`Folder#accept` 里递归让子节点 `accept(visitor)` 可自动遍历整棵树；Java 21 环境下也可结合 `sealed interface` + `switch` 模式匹配消除访问者样板代码（见 `06-modern-java21/modern_visitor_sealed`）。

## 4. 何时别用 / 避坑红线

- **命门取舍（把开闭原则掰成两半）**：访问者**对“加操作”完全开放，对“加对象类型”彻底关闭**。如果以后要频繁新增第四、第五种商品类型，每加一种就必须修改 `ProductVisitor` 接口及所有已有访问者。
- **判断口诀**：“对象类型稳吗？操作种类多吗？”——两个都“是”才用访问者；只要类型常变就千万别碰。

## 5. 完整故事与原文入口

想看老陈讲“accept 亮身份、visit 派活儿”以及“文件系统 `File/Folder` 二次复盘”，请读公众号 **「我爱吃薯条111」** 原文：  
→ **[`#24（上）| 访问者模式：把"操作"从一堆类里请出去`](https://mp.weixin.qq.com/s/imVY9BmriroqFqj6O0JLhg)**  
→ **[`#24（下）| 访问者模式：换个例子再走一遍，顺便说说它的"坑"`](https://mp.weixin.qq.com/s/gEaImvAzTJqzHHJcp102BQ)**

## 推荐 4 步精读顺序

1. **先看反面教材，看清 `instanceof` 瀑布怎么静默算错钱**：读 [`before/NaiveProductOperationService.java`](before/NaiveProductOperationService.java)，看漏掉 `ServiceItem` 分支后为何编译不报错却返回 `0.0`。
2. **攻克全系列最烧脑的“双重分派两步走”**：对照 [`after/Product.java`](after/Product.java) 和 [`after/PhysicalProduct.java`](after/PhysicalProduct.java)（再扫一眼 [`after/ServiceProduct.java`](after/ServiceProduct.java)），逐字读懂 `accept(visitor) -> visitor.visit(this)` 如何用“运行时多态 + 编译期重载”精确路由。
3. **再看操作如何独立成长、不碰商品类**：读 [`after/ProductVisitor.java`](after/ProductVisitor.java)、[`after/PriceVisitor.java`](after/PriceVisitor.java) 和 [`after/ShippingVisitor.java`](after/ShippingVisitor.java)，体会“新增操作只加访问者、不动商品类”。
4. **运行单测亲眼见证扩展财务对账单零改动商品类**：读 [`VisitorProductTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/behavioral/p24_visitor/VisitorProductTest.java)，并执行单跑命令：
   ```bash
   mvn -B -pl 03-behavioral test -Dtest=VisitorProductTest
   ```

## 合上代码自检一问

先问自己两个问题再决定要不要上访问者：你的业务里“对象类型稳不稳、操作种类多不多”？如果下季度产品就会新增第四、第五种商品类型，强行上访问者是不是反而让你每加一个商品类就得把所有 Visitor 全改一遍？
