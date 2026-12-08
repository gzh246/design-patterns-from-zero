# #14 | 享元模式：海量订单地图图标 `MarkerIcon` 共享防 OOM

## 1. 线上事故 / 痛点现场

运营大屏需要渲染城市实时配送地图：全城同时有数十万个进行中订单，每个点要显示“取餐中 / 配送中 / 已到店 / 已送达 / 异常件”等图标。
如果每个 `OrderMarker` 都自己持有一份 `byte[] iconImage`，本地几百个点看着丝滑，预发加载 10,000+ 订单时就会把同 5 张图标图片在内存里复制上万份，直接引发内存飙升与 OOM。

## 2. Before 反例与测试锚点

- `before.OrderMarker`：将经纬度（外部状态）和 `byte[] iconImage`（内部状态）焊死在同一个对象里，构造 10,000 个点位就分配 10,000 份独立图片数组。
- 测试锚点：`FlyweightPatternTest#before_creatingTenThousandMarkersAllocatesTenThousandIconPayloads` 复现 10,000 个标记分配 10,000 个不同 `byte[]` 实例的冗余内存爆炸。

## 3. After 重构设计

把状态拆成两半——**内部状态共享，外部状态传入**：
- **享元对象 `after.MarkerIcon`**：仅持有可共享的内部状态（`type` 与 `byte[] image`），提供 `draw(double lat, double lng)` 在渲染时接收外部经纬度；
- **享元工厂 `after.IconFactory`**：使用 `ConcurrentHashMap` 按 `type` 缓存复用 `MarkerIcon`，保证同一类型全局只创建一份共享实例；
- 验证测试：`FlyweightPatternTest#after_iconFactorySharesFiveIntrinsicIconsAcrossTenThousandMarkers` 对 10,000 个配送标记通过 `assertSame` 与引用身份集合验证：内存中实际共享的 `MarkerIcon` 实例只有 5 个。

## 4. 何时别用 / 避坑红线

- **只在“海量对象 + 大量重复 + 内存吃紧”时才上**：如果对象只有几百个、或者每个都长不一样，引入享元工厂和内外状态拆分反而降低可读性。
- **享元 vs 单例**：单例求“全局唯一”（如连接池）；享元求“相同类型合并共用一份以省内存”（可以有 5 种各 1 份）。
- **外部状态不可污染内部状态**：共享的 `MarkerIcon` 必须是不可变的，绝不能在 `MarkerIcon` 内部偷偷存某个订单的经纬度，否则多线程/多订单渲染直接串台。

## 5. 完整故事与老陈对话入口

想看预发地图 OOM 排查、享元 vs 单例辨析以及 `Integer.valueOf(-128~127)` / `String` 常量池实例，请阅读公众号 **「我爱吃薯条111」** 系列文章：  
→ **[`#14 | 享元模式：几十万个对象，挤进一点点内存`](https://mp.weixin.qq.com/s/6tBK2LLbhfr5JtfQfzDYRw)**（见 [全系列篇目索引](../../../../../../../../../docs/ARTICLE_MAPPING.md)）

## 推荐 4 步精读顺序

1. **看内存爆炸反例**：打开 [`before/OrderMarker.java`](before/OrderMarker.java)，看清外部经纬度与 4KB `iconImage` 焊死在同一个对象里时，1 万个订单如何白白复制出 1 万份重复数组。
2. **看内部状态与外部状态拆分**：精读 [`after/MarkerIcon.java`](after/MarkerIcon.java) 与 [`after/DeliveryMarker.java`](after/DeliveryMarker.java)，分清谁是不可变共享的内部状态（`type`/`image`）、谁是每次随调用传入的外部状态（`lat`/`lng`）。
3. **看享元共享缓存池**：打开 [`after/IconFactory.java`](after/IconFactory.java)，看清 `ConcurrentHashMap#computeIfAbsent` 如何把全城上万个标记收口成 5 个共享图标实例。
4. **跑对比测试验证**：阅读 [`FlyweightPatternTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/structural/p14_flyweight/FlyweightPatternTest.java) 并执行单跑命令验证 10,000 份数组压缩为 5 个共享实例：
   ```bash
   mvn -B -pl 02-structural test -Dtest=FlyweightPatternTest
   ```

## 合上代码自检一问

> 如果有人图省事，在共享的 `MarkerIcon` 里顺手加了一个 `private double lat;` 字段、每次渲染前 `setLat(...)`，十万个订单并发画图时会出什么线上事故？另外，享元池里的共享对象和单例模式到底差在哪儿？
