# #番外1 解释器模式：那个我劝你别轻易用的模式

## 1. 线上事故 / 痛点现场

营销运营想自己配领券规则，比如 `(age > 18 OR vip == true) AND spend >= 1000`。开发者自作聪明用 `String.split("AND")` / `String.split("OR")` 硬拆规则串，一遇到括号嵌套和优先级就当场报错或把 `OR` 和 `AND` 的顺序全算反。

## 2. Before 反例与测试锚点

- `before.NaiveRuleEvaluator`：仅靠字符串切割处理 `OR` / `AND`，无法识别括号边界。
- 测试锚点 `InterpreterRuleTest#before_naiveStringSplitFailsOnNestedParentheses`：解析 `(age > 18 OR vip == true) AND spend >= 1000` 时把 `"(age"` 当成字段名，直接抛出 `IllegalArgumentException`。

## 3. After 重构设计

- **递归语法树（AST）**：`after.Expression` 为统一求值节点，`ComparisonExpression`（终结符）负责比较，`AndExpression` / `OrExpression`（非终结符）负责递归组合求值。
- **语法解析器**：`after.RuleParser` 通过词法分词与递归下降解析正确构建 AST，原生处理任意嵌套括号与 `AND > OR` 优先级（见 `InterpreterRuleTest#after_astExpressionEvaluatesNestedParenthesesAccurately`）。

## 4. 何时别用 / 避坑红线（老陈劝退边界）

**解释器是 23 种 GoF 模式中实战最不建议轻易手写的一个！**
1. **语法复杂度会指数级膨胀**：今天加括号，明天加 `NOT`、函数调用、算术优先级，很快演变成半个编译器。
2. **性能通常较差**：多层递归树求值远慢于编译期代码。
3. **95% 的业务场景请改用「策略 + 配置」或现成引擎**：对于“字段 + 运算符 + 值”的领券规则，更务实的做法是把每个条件判断做成 `RuleStrategy` 并用 JSON/YAML 配置组合；若真要支持自由表达式，直接上 Spring SpEL、Groovy 或 Drools 规则引擎——**能用现成的，就别自己从炼矿石开始造牛刀**。
4. **唯一主场**：确实需要一门外部无替代品、且语法长期稳定的专属小语言（DSL / 公式计算引擎 / 查询语言）。

## 5. 完整故事与原文入口

想看“从矿石开始炼牛刀”的老陈劝退金句与正则/SQL/SpEL 思想对比，请读公众号 **「我爱吃薯条111」** 原文：  
→ **`#番外1 | 解释器模式：那个我劝你别轻易用的模式`**

## 推荐 4 步精读顺序

1. **先看反面教材，明白 `String.split` 为什么扛不住括号**：读 [`before/NaiveRuleEvaluator.java`](before/NaiveRuleEvaluator.java)，看硬拆字符串遇到 `(age > 18 OR vip == true)` 时为何直接崩掉。
2. **再看语法树节点如何分成终结符与非终结符**：依次读 [`after/Expression.java`](after/Expression.java)、[`after/ComparisonExpression.java`](after/ComparisonExpression.java)（叶子节点）以及 [`after/AndExpression.java`](after/AndExpression.java) / [`after/OrExpression.java`](after/OrExpression.java)（递归组合分支）。
3. **最后扫一遍解析器如何把文本变成语法树**：读 [`after/RuleParser.java`](after/RuleParser.java)，顺手记住“95% 的业务别自己写解释器，优先用策略+配置或 SpEL”。
4. **运行单测亲眼验证嵌套括号与优先级求值**：读 [`InterpreterRuleTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/behavioral/p29_interpreter/InterpreterRuleTest.java)，并执行单跑命令：
   ```bash
   mvn -B -pl 03-behavioral test -Dtest=InterpreterRuleTest
   ```

## 合上代码自检一问

当运营提出“我想自己在后台配领券条件”时，你的第一反应是兴奋地手写一套递归下降解释器，还是先评估能不能用“策略 + JSON 配置”或直接引入 Spring SpEL 半天搞定？
