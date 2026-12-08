# 现代轻量值对象：`record` + 紧凑构造器替代“简单 Builder 样板”

> 对应公众号 **`番外6 | Java 8 到 21：哪些设计模式被新语法"干掉"了？`**（建造者演进）

## 1. 对比效果

- **`classic.ClassicCouponRule`**：只有 4 个必填不可变字段，为了不要 setter 并在构造时校验，写了近 80 行 `Builder` + `equals/hashCode/toString` 样板。
- **`modern.ModernCouponRule`**：Java `record` + 紧凑构造器（`public ModernCouponRule { ... }`）20 行搞定不可变、构造期校验与值语义。

## 2. 边界：什么时候 Builder 依然不可替代？

当对象像 `#06` 里的复杂 `Order` 一样拥有 **10+ 个字段、且大量为可选字段、同类型参数容易传反（如 `stock` 与 `productId`）** 时，具名链式 `Builder` 仍然比长位置参数的 `record` 构造器安全得多。

## 3. 推荐精读步骤

1. **先看传统样板有多重**：打开 [`ClassicCouponRule.java`](classic/ClassicCouponRule.java)，数一下仅为了表达 4 个只读字段并做校验，一共写了多少行 `Builder`、`getter` 与 `equals/hashCode/toString`。
2. **再看现代 `record` + 紧凑构造器**：打开 [`ModernCouponRule.java`](modern/ModernCouponRule.java)，重点看 `public ModernCouponRule { ... }` 如何在不写形参列表和 `this.xxx = xxx` 的前提下，同时完成参数校验与 `trim()` 清洗。
3. **跑对照测试验证值语义与校验行为**：打开 [`ModernRecordBuilderTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/modern21/ModernRecordBuilderTest.java)，运行：
   ```bash
   mvn -B -Pjava21 -pl 06-modern-java21 -Dtest=ModernRecordBuilderTest test
   ```

## 4. 合上代码自检一问

> 既然 `record` 的紧凑构造器已经能在构造期做完所有校验，为什么面对 12 个参数（其中 6 个可选、还有 3 个都是 `boolean`）的下单对象时，**直接用 `new OrderRecord(...)` 仍然很危险**？这时 `record` 和 `Builder` 能否组合使用？

## 5. 完整故事与原文入口

请读公众号 **「我爱吃薯条111」** 原文：`番外6 | Java 8 到 21：哪些设计模式被新语法"干掉"了？`。
