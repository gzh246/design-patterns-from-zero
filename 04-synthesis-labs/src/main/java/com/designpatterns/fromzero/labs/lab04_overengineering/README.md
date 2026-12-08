# Lab 04：过度设计的 8 个信号（30 行硬拆 150 行反例）

> 对应公众号 **`番外3 | 过度设计的 8 个信号：你可能正在用模式毁掉你的代码`**

## 1. 故事对照：干一模一样的事，为什么差 10 倍复杂度？

需求极其朴素：**解析配置文件（仅 JSON 与历史遗留 XML 两种，未来不再扩展）**。

- **`simple.SimpleConfigParser`**：1 个类、约 35 行，一眼看懂。
- **`overengineered.*`**：硬塞进“策略 + 单例工厂 + 建造者 + 装饰器”四套模式，膨胀成 **9 个类/类型、160+ 行代码**，新人想看“到底怎么解析的”要跳五六层。

## 2. 过度设计的 8 个自查信号

1. **为“不存在的变化”做扩展**：脑补“万一以后加 YAML”，违背 YAGNI。
2. **接口只有一个实现，且永远只有一个**：纯仪式跳转（如只有单个业务实现却硬抽接口）。
3. **为了用模式而设计，而不是为了解决问题**：拿着锤子找钉子。
4. **抽象层数多到跳七八跳才能找到真正干活的代码**：Service → Builder → Singleton Factory → Decorator → Strategy。
5. **脚手架比房子还大**：配置/抽象/工厂代码远多于业务本身。
6. **用模式解决了一个问题，却引入了俩新问题**：调试栈深、全局状态难测。
7. **没法用一句话跟同事讲清为什么这么设计**：理由全是“万一”“比较有扩展性”。
8. **删掉这个“设计”，代码反而更好懂**：终极测试——删掉它！

## 3. 真正该用模式的唯一信号

> **当“变化”已经真实地、反复地发生，并且开始让你痛苦时，才用模式去隔离它。**  
> 好的设计往往是“重构”出来的，不是“预测”出来的。

## 4. 推荐精读步骤

1. **先看朴素正例**：打开 [`SimpleConfigParser.java`](simple/SimpleConfigParser.java)，用 30 秒看完 JSON / XML 两种固定格式的解析逻辑。
2. **再看反面“模式博物馆”**：打开入口 [`OverengineeredConfigService.java`](overengineered/OverengineeredConfigService.java)，沿着调用链依次点开 [`ParserRequestBuilder.java`](overengineered/ParserRequestBuilder.java)、[`ParserStrategyFactory.java`](overengineered/ParserStrategyFactory.java)、[`AuditParserDecorator.java`](overengineered/AuditParserDecorator.java)，亲身感受“为了干一模一样的事却跳 5 层、读 9 个文件”的认知负担。
3. **跑对照测试确认行为完全等价**：打开 [`Lab04OverengineeringTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/labs/Lab04OverengineeringTest.java)，单跑本实验测试：
   ```bash
   mvn -B -pl 04-synthesis-labs -Dtest=Lab04OverengineeringTest test
   ```

## 5. 合上代码自检一问

> 既然本实验反感过度设计，那究竟要出现什么**真实信号**（而不是“万一以后会加”），才说明应该把 [`SimpleConfigParser.java`](simple/SimpleConfigParser.java) 重构成策略模式或工厂模式？

## 6. 完整故事与原文入口

想看“我”把 9 个类删回 30 行并被老陈点醒的完整自白，请读公众号 **「我爱吃薯条111」** 原文：`番外3 | 过度设计的 8 个信号`。
