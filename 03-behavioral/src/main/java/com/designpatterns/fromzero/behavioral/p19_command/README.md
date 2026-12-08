# #19 命令模式：把“要干的事”打包成一个对象

## 1. 线上事故 / 痛点现场

运营在后台批量给 200 个 SKU 改价，原本想填 `99.0`，手抖填成了 `9.9`，点完确认才发现大事不妙——但系统里直接调 `service.updatePrice(...)` 覆盖了数据库价格，**旧价格直接蒸发，没有任何撤销能力**。

## 2. Before 反例与测试锚点

- `before.DirectProductPriceService#updatePrice`：直接覆写价格 Map，不保留任何操作对象与旧值快照（`supportsUndo() == false`）。
- 测试锚点 `CommandUndoTest#before_directPriceUpdateLosesPreviousPriceWithoutUndo`：从 `99.0` 错改成 `9.9` 后，服务无法回退到 `99.0`。

## 3. After 重构设计

- **命令接口**：`after.Command` 约定 `execute()` 与 `undo()`。
- **自带后悔药的命令对象**：`after.UpdatePriceCommand` 在 `execute()` 时先通过 `ProductPriceService#snapshotPrices` 保存旧价格，再执行改价；`undo()` 时通过 `restorePrices` 精确还原。
- **历史栈调用者**：`after.CommandInvoker` 维护 `Deque<Command>` 历史栈，`undoLast()` 弹出最近一次命令并执行逆向还原（见 `CommandUndoTest#after_updatePriceCommandAndInvokerUndoRestores99`）。

## 4. 何时别用 / 避坑红线

- **不需要撤销、排队、异步或操作日志的普通调用别硬包命令**：简单的 `service.save()` 直接调用最清晰。
- **和备忘录模式对比**：命令模式存“操作及其逆向动作”（倒着走回去）；备忘录存“整份状态快照”（直接覆盖回存档点）。

## 5. 完整故事与原文入口

想看运营手抖改价 `99.0 -> 9.9` 的群聊还原与老陈凌晨写 SQL 回滚往事，请读公众号 **「我爱吃薯条111」** 原文：  
→ **[`#19 | 命令模式：把"要干的事"打包成一个对象`](https://mp.weixin.qq.com/s/fW7uPXuf9zSydyvMgy_oag)**

## 推荐 4 步精读顺序

1. **先看事故现场，感受“直接调方法”没有后悔药的痛**：读 [`before/DirectProductPriceService.java`](before/DirectProductPriceService.java)，看一次直接覆写如何让旧价格彻底蒸发。
2. **再看命令契约与自带旧值快照的具体命令**：依次读 [`after/Command.java`](after/Command.java) 和 [`after/UpdatePriceCommand.java`](after/UpdatePriceCommand.java)，重点看 `execute()` 为何必须先存 `oldPrices` 再改价，以及 `undo()` 如何配对还原。
3. **重点看历史栈调用者如何支持连续回退**：读 [`after/CommandInvoker.java`](after/CommandInvoker.java)，理解 LIFO 栈与“只认 `Command` 接口不认具体业务”的解耦设计。
4. **运行单测亲手体验“99.0 → 9.9 → 一键撤回 99.0”**：读 [`CommandUndoTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/behavioral/p19_command/CommandUndoTest.java)，并执行单跑命令：
   ```bash
   mvn -B -pl 03-behavioral test -Dtest=CommandUndoTest
   ```

## 合上代码自检一问

如果明天运营反馈“我不小心把 200 个商品批量改错了价，能不能点一下撤销回到改之前”，你现在写的是直接改库的 `updatePrice(...)`，还是先留了旧值快照、带 `undo()` 的命令对象？
