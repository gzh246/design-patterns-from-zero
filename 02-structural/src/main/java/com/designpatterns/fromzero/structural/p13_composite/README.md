# #13 | 组合模式：商品分类树 `CatalogNode`

## 1. 线上事故 / 痛点现场

商品类目天然是一棵树：“电器”下面有“手机”“电脑”，“手机”下面还有“智能手机”“老人机”，叶子才是具体商品。
一开始把 `Product` 和 `Category` 写成两个完全无关的类，还把 `Category` 拆成 `subCategories` 与 `products` 两个列表。结果无论统计件数还是算总价，调用方都必须在外面写一堆 `if (node instanceof Category) ... else if (node instanceof Product) ...` 并手写递归分叉。

## 2. Before 反例与测试锚点

- `before.Product`、`before.Category` 与 `before.LegacyCatalogStatsService`：调用方被迫感知并区分枝和叶，无法用统一接口操作单个商品与整棵分类树。
- 测试锚点：`CompositePatternTest#before_productAndCategoryCannotBeHandledThroughOneUniformInterface` 复现必须使用 `Object` + `instanceof` 分支与双列表分别遍历的痛点。

## 3. After 重构设计

让“一个”和“一群”长一个样：
- 定义统一接口 `after.CatalogNode`（`getName()`、`count()`、`totalPrice()`）；
- 叶子 `after.Product` 实现 `CatalogNode`：`count()` 恒返回 `1`，`totalPrice()` 返回商品单价；
- 容器 `after.Category` 也实现 `CatalogNode`，内部只维护一个 `List<CatalogNode> children`，调用 `child.count()` / `child.totalPrice()` 自然递归汇总整棵子树。
- 验证测试：`CompositePatternTest#after_catalogNodeComputesRecursiveCountAndPriceUniformly` 证明无论传入单品还是 3 层嵌套类目，调用方只认 `CatalogNode` 即可得到准确件数与总价。

## 4. 何时别用 / 避坑红线

- **安全式 vs 透明式**：本实验采用**安全式**（`add`/`remove` 只放在 `Category` 上，避免叶子 `Product` 被迫实现无意义的 `add` 并违反 ISP）；如果极度追求“连构建树时都不用判类型”，才考虑透明式。
- **只针对“递归的树”，别套在扁平列表上**：没有“整体套部分、部分还能再套”的嵌套结构，一个 `List` 就够了。

## 5. 完整故事与老陈对话入口

想看“安全式 vs 透明式”权衡以及文件系统 / DOM 树对照，请阅读公众号 **「我爱吃薯条111」** 系列文章：  
→ **[`#13 | 组合模式：让"一个"和"一群"长一个样`](https://mp.weixin.qq.com/s/8ZT8vaIpHaA-zMrzSDAnvw)**（见 [全系列篇目索引](../../../../../../../../../docs/ARTICLE_MAPPING.md)）

## 推荐 4 步精读顺序

1. **看枝叶分离的丑陋分支**：打开 [`before/Category.java`](before/Category.java) 与 [`before/LegacyCatalogStatsService.java`](before/LegacyCatalogStatsService.java)，感受没有统一接口时拆成双列表加 `instanceof` 分支的别扭。
2. **看统一接口与叶子终点**：对照 [`after/CatalogNode.java`](after/CatalogNode.java) 与 [`after/Product.java`](after/Product.java)，看清叶子节点如何实现统一接口并充当递归终止条件。
3. **精读容器递归聚合**：打开 [`after/Category.java`](after/Category.java)，重点盯住 `List<CatalogNode> children` 以及 `count()`/`totalPrice()` 里如何不写一行 `instanceof` 就能穿透整棵嵌套子树。
4. **跑对比测试验证**：阅读 [`CompositePatternTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/structural/p13_composite/CompositePatternTest.java) 并执行单跑命令验证 3 层分类树统计与动态移除节点：
   ```bash
   mvn -B -pl 02-structural test -Dtest=CompositePatternTest
   ```

## 合上代码自检一问

> `Category#count()` 里面一行 `instanceof` 都没写，它是怎么自动穿透三层嵌套类目把所有商品件数加对的？另外，这里为什么故意不把 `add`/`remove` 写进 `CatalogNode` 接口里？
