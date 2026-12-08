# 现代访问者模式：`sealed interface` + `record` + Java 21 `switch` 模式匹配

> 对应公众号 **`番外6 | Java 8 到 21：哪些设计模式被新语法"干掉"了？`**（第三刀）

## 1. 告别双重分派体操

- **传统访问者（`classic/`）**：为了让“新增操作不改商品类、且编译期防漏分支”，不得不给每个商品塞 `accept(Visitor)` 再回调 `visitor.visitXxx(this)`。
- **Java 21 现代方案（`modern/`）**：
  1. `sealed interface Product permits Physical, Virtual, Service` 锁死子类型集合；
  2. `record` 一行定义不可变数据载体；
  3. `ProductOperations` 用 Java 21 穷尽 `switch` 模式匹配 + `record` 解构——**刻意不写 `default` 分支**。一旦未来新增第 4 种商品，所有漏改的 `switch` 在编译期直接标红报错。

## 2. 什么核心权衡没变？

> 双重分派这套历史体操可以体面退休，但**“数据结构稳定、操作频繁增加”**的适用前提一点没变。如果商品类型本身天天大增，加类型依然要补全所有 `switch`。

## 3. 推荐精读步骤

1. **先回顾传统双重分派痛点**：打开 [`ClassicProduct.java`](classic/ClassicProduct.java)、[`ClassicPhysical.java`](classic/ClassicPhysical.java) 与 [`ClassicPriceVisitor.java`](classic/ClassicPriceVisitor.java)，看清 `accept(visitor) -> visitor.visitPhysical(this)` 这套来回踢皮球的“两跳”写法。
2. **再看 Java 21 密封模型**：打开 [`Product.java`](modern/Product.java)（`sealed interface ... permits`）与 [`Physical.java`](modern/Physical.java) / [`Virtual.java`](modern/Virtual.java) / [`Service.java`](modern/Service.java)，感受商品类如何回归纯粹的数据 `record`。
3. **重点看无 `default` 的穷尽 `switch`**：打开 [`ProductOperations.java`](modern/ProductOperations.java)，细读 `record` 解构语法与省略 `default` 带来的编译期防漏能力，最后运行 [`ModernVisitorSealedTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/modern21/ModernVisitorSealedTest.java)：
   ```bash
   mvn -B -Pjava21 -pl 06-modern-java21 -Dtest=ModernVisitorSealedTest test
   ```

## 4. 合上代码自检一问

> 在 [`ProductOperations.java`](modern/ProductOperations.java) 的 `calcPrice` 里，如果有人为了“保险起见”顺手多加了一行 `default -> 0.0;`，当未来业务在 `Product` 的 `permits` 里新增第 4 种商品 `GiftCard` 时，会发生什么隐患？

## 5. 完整故事与原文入口

想看“我”如何从第 24 篇绕晕的双重分派里彻底解脱，请读公众号 **「我爱吃薯条111」** 原文：`番外6 | Java 8 到 21：哪些设计模式被新语法"干掉"了？`。
