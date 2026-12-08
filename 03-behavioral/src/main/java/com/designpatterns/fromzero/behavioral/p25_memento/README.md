# #25 备忘录模式：给对象的状态，存一颗“后悔药”

## 1. 线上事故 / 痛点现场

双十一前运营配了一上午大促会场 `ActivityConfig`（满减规则、优惠券、楼层布局），想临时试调一下楼层排序效果，结果一通操作把布局改乱了，想退回中午那版——系统没有存档功能，一上午配置彻底回不去了。

如果在外面把所有字段逐个 `get` 出来存，又会逼着 `ActivityConfig` 把内部校验状态和可变集合全暴露出去，亲手砸坏封装。

## 2. Before 反例与测试锚点

- `before.MutableActivityConfig`：原地覆盖布局、楼层和规则，既破坏旧配置，又没有快照回退入口（`supportsRollback() == false`）。
- 测试锚点 `MementoConfigTest#before_overwritingConfigDestroysPriorLayoutWithoutRollback`：覆写配置后无法恢复修改前的楼层和规则。

## 3. After 重构设计

- **原发器**：`after.ActivityConfig` 自己提供 `save()` 打包快照与 `restore(ConfigMemento)` 还原状态，内部只暴露防御性拷贝或只读视图。
- **备忘录**：`after.ConfigMemento` 内部成员不可变且仅对同包原发器提供包级私有读取方法，外部与管理者都无法偷看或篡改快照。
- **管理者**：`after.ConfigHistory` 只用栈保管 `ConfigMemento` 盒子，实现多版本“后悔药”一键回退（见 `MementoConfigTest#after_historyAndMementoRestoreSnapshotWithoutBreakingEncapsulation`）。

## 4. 何时别用 / 避坑红线

- **大对象高频存档要防内存爆炸**：每次 `save()` 都是全量状态拷贝，实战中需要限制历史栈最大深度或只存增量 diff。
- **和命令模式区分**：命令模式的 `undo` 是“存操作并反向重做”；备忘录是“存状态快照并直接覆盖回档”。

## 5. 完整故事与原文入口

想看运营回不去的经典现场以及老陈总结的“备忘录 vs 命令 undo”对比，请读公众号 **「我爱吃薯条111」** 原文：  
→ **[`#25 | 备忘录模式：给对象的状态，存一颗"后悔药"`](https://mp.weixin.qq.com/s/UWSQz4VPdii25UYCAptOlg)**

## 推荐 4 步精读顺序

1. **先看反面教材，感受原地覆盖无档可回的痛**：读 [`before/MutableActivityConfig.java`](before/MutableActivityConfig.java)，看楼层和满减规则被覆盖后为什么回不去了。
2. **再看密封黑盒如何守住封装红线**：精读 [`after/ConfigMemento.java`](after/ConfigMemento.java)，重点留意“0 个 `public` 方法 + 不可变集合防御拷贝”的两把封装锁。
3. **对照原发器与保管人的清晰分工**：依次读 [`after/ActivityConfig.java`](after/ActivityConfig.java)（自己 `save()` 和 `restore()`）与 [`after/ConfigHistory.java`](after/ConfigHistory.java)（只管黑盒栈，不窥探字段）。
4. **运行单测亲眼验证多版本回退与零 public 方法封装校验**：读 [`MementoConfigTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/behavioral/p25_memento/MementoConfigTest.java)，并执行单跑命令：
   ```bash
   mvn -B -pl 03-behavioral test -Dtest=MementoConfigTest
   ```

## 合上代码自检一问

如果为了做撤销功能，你在外部把配置对象里十几个私有字段和内部校验码全都开出 `public setter` 来手动备份还原，你到底是修好了回滚功能，还是顺手把对象封装砸了个稀巴烂？
