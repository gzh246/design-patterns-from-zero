# #22 迭代器模式：你天天写的 for-each，背后就是它

## 1. 线上事故 / 痛点现场

周五下班前，运营拿着两份「在售商品」报表找上门：后台显示 **12,000**，周报脚本只跑出 **8,000**，整整少了 **4,000** 个。

根因是商品数据来自三个地方——数组 `Product[]`、`ArrayList` 和树形分类 `Category`。调用方写了三套遍历代码，写树形分类时直接复制了 List 的单层 `for` 循环却**忘了递归子分类**，导致子分类下的 4,000 个在售商品全部漏统计。

## 2. Before 反例与测试锚点

- `before.LegacyProductReport#countInStock`：调用方直接面向 `Product[]` 下标、`List.get(i)` 和 `LegacyCategory.getProducts()` 三种存储结构编写遍历循环，在树形节点处漏掉子分类递归。
- 测试锚点 `IteratorCatalogTest#before_copiedLoopMissesSubCategoryProductsAndUndercounts4000`：数组 4,000 + List 4,000 + 子分类树 4,000 共 12,000 个在售商品，旧报表仅统计出 `8,000`（漏掉 4,000 个）。

## 3. After 重构设计

- **统一容器接口**：`after.CatalogCollection extends Iterable<Product>`，统一对外提供 `Iterator<Product> iterator()`。
- **三套底层细节各自封装**：
  - `ArrayProductCatalog` 内部用 `ArrayIterator` 隐藏 `Product[]` 下标；
  - `ListProductCatalog` 委托 `List.iterator()`；
  - `CategoryTreeCatalog` 内部用显式栈 `CategoryTreeIterator` 惰性深度优先遍历多层子分类，不暴露树形递归细节。
- **调用方彻底解耦**：`ProductReportService#countInStock` 只认 `CatalogCollection` 与增强 `for-each`，一套循环同时拿下 12,000 个商品（见 `IteratorCatalogTest#after_catalogCollectionUnifiesTraversalAcrossArrayListAndTree`）。

## 4. 何时别用 / 避坑红线

- **日常开发优先用 JDK 现成集合与 `for-each`**：`java.util.Iterator` 与 `Iterable` 早已内化为 Java 基础设施，只有自定义树/特殊容器时才需自己写迭代器。
- **遍历时别直接增删原集合**：直接 `list.remove(...)` 会触发 fail-fast 抛出 `ConcurrentModificationException`，应使用 `iterator.remove()` 或先收集再移除。

## 5. 完整故事与原文入口

想看 12,000 vs 8,000 报表风波、老陈“数组换 List 漏改一处预发少一半”旧伤，以及 fail-fast 踩坑提示，请读公众号 **「我爱吃薯条111」** 原文：  
→ **[`#22 | 迭代器模式：你天天写的 for-each，背后就是它`](https://mp.weixin.qq.com/s/pDb1UujztmDcRBaaITkpGA)**

## 推荐 4 步精读顺序

1. **先看反面教材，找到少算 4,000 个商品的元凶**：读 [`before/LegacyProductReport.java`](before/LegacyProductReport.java)，看三套底层结构如何逼着调用方写出三段循环并在树形节点处漏掉递归。
2. **再看统一协议与三套封装实现**：依次读 [`after/CatalogCollection.java`](after/CatalogCollection.java)、[`after/ListProductCatalog.java`](after/ListProductCatalog.java)（重点读 `modCount` fail-fast 避坑注释）与 [`after/CategoryTreeCatalog.java`](after/CategoryTreeCatalog.java)（看栈式 DFS 如何藏起树形递归）。
3. **再看调用方如何彻底“失明”于底层结构**：读 [`after/ProductReportService.java`](after/ProductReportService.java)，看一套 `for-each` 如何同时搞定数组、List 和树。
4. **运行单测亲眼验证 8,000 → 12,000 的修复效果**：读 [`IteratorCatalogTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/behavioral/p22_iterator/IteratorCatalogTest.java)，并执行单跑命令：
   ```bash
   mvn -B -pl 03-behavioral test -Dtest=IteratorCatalogTest
   ```

## 合上代码自检一问

如果明天某个商品数据源的底层存储从 `ArrayList` 换成了分页拉取或树形结构，你那段统计报表代码需要跟着重写循环吗？如果在 `for-each` 循环里边遍历边调 `list.remove(...)`，你答得出来为什么会炸 `ConcurrentModificationException` 吗？
