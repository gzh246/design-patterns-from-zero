# Kata 03：多参数下单建造者重构（Builder）

> 对应公众号 **`#06 | 建造者模式：16 参数 Order 构造函数传反致超卖`**

## 问题描述

老陈刚入职那年写的 `Order` 类暴露了一个 10 参数的“望远镜构造函数”，调用方一不小心就会把 `quantity`、`unitPriceCents`、`discountCents` 或两个 `boolean` 传反；更糟糕的是，现在的 `starter/Order.Builder` 只是个空壳：

1. `build()` 对必填字段（`orderId`、`userId`、`skuId`、`shippingAddress`）和数值不变量（`quantity > 0`、`unitPriceCents > 0`、`0 <= discountCents <= subtotal`）完全不检查，能构造出空地址、负数应付金额的“幽灵订单”。
2. `build()` 内部调用老构造函数时把 `giftWrap` 和 `priorityDelivery` 两个布尔参数写反了位置。

## 重构约束

- 只修改 `kata03_order_builder/starter/` 下的源码，不改动任何测试文件。
- 保持 `Order.builder()`、`Order.Builder` 链式方法及 `Order` 的全部 getter 与 `calculatePayableCents()` 签名兼容。

## 验收标准

1. **命名装配准确性**：所有字段（尤其是 `giftWrap` 与 `priorityDelivery`、`quantity` 与 `unitPriceCents`）按名称精确绑定，不发生错位。
2. **构建期全量不变量校验**：缺失必填字符串、`quantity <= 0`、`unitPriceCents <= 0`、`discountCents < 0` 或 `discountCents > quantity * unitPriceCents` 时，`build()` 必须在对象诞生前抛出 `IllegalArgumentException`。
3. **封口构造函数**：建议将 `Order` 构造函数收口为 `private`（仅通过 `Order.builder()` 创建），防止外部继续误调长参数构造。

## 提示（Hints）

- `Builder.build()` 是校验跨字段不变量（例如 `discountCents <= quantity * unitPriceCents`）的最佳位置，校验通过后再一次性构造不可变 `Order`。

## 代码与测试导航

- **动手起点（`starter/`）**：[`Order.java`](starter/Order.java)
- **验收测试（通关标准）**：[`Kata03StarterAcceptanceTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata03_order_builder/Kata03StarterAcceptanceTest.java)（坏味道复现：[`Kata03StarterSmellTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata03_order_builder/Kata03StarterSmellTest.java)）
- **参考解法（通关后再对照 `reference/`）**：[`Order.java`](reference/Order.java) | [`Kata03ReferenceAcceptanceTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata03_order_builder/Kata03ReferenceAcceptanceTest.java)

## 验证命令

```bash
mvn -B -pl 05-refactor-katas test -Pverify-starter -Dtest=Kata03StarterAcceptanceTest
```

## 通关后自检一问

> 像 `discountCents <= quantity * unitPriceCents` 这种涉及多个字段联动的不变量校验，为什么只能放在 `Builder.build()` 统一检查，而不能在单个 setter（比如 `discountCents(long)`）里提前校验？
