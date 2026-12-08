# 从零到一：新手通关学习路线图（Learning Path）

欢迎来到 **「从零吃透设计模式」电商事故实验室**。

全仓库共有 7 个模块、380+ 个 Java 文件——**千万不要把这里当成字典从头硬背，也不要一口气把 23 种模式全塞进脑子里。** 设计模式学不会、学完忘得快，绝大多数时候不是因为难，而是因为**顺序不对 + 只看不练**。

这份指南帮你把整个仓库拆成 **4 阶由浅入深的通关路线**，目标只有一个：**让你真正把“隔离变化”的眼光内化成自己的东西。**

---

## 开始前的 3 分钟准备

### 1. 先跑通一次全量测试（确认环境正常）
在仓库根目录运行：

```bash
mvn -B test
```

看到 `BUILD SUCCESS`（JDK 17 下默认跑通 `00`～`05` 模块全部测试）就说明你的本地实验环境完全就绪，无需装任何 MySQL 或 Redis。

### 2. 日常只跑“你正在学的这一篇”
学习单个模式时，不需要每次跑全仓测试：
- **在 IntelliJ IDEA 中**：直接打开对应 `*Test.java` 文件，点击测试方法左侧的绿色小三角 ▶ 即可单跑（强烈建议打断点 `Debug` 单步走一遍！）。
- **在命令行中**：使用 `-pl 模块名 -Dtest=测试类名`，例如只跑开篇支付重构实验：
  ```bash
  mvn -B -pl 00-design-principles test -Dtest=OpeningPaymentTest
  ```

### 3. 两个提前打招呼的小细节（防止新手一进门就懵）
- **关于 `acceptance/` 目录**：每个模块的 `src/test` 里都有一个 `acceptance/*BlackBoxAcceptanceTest.java`，那是本仓库用于 CI 自动验收的“工程质检套件”，**学习模式时直接忽略它**，专心看 `pXX_*Test.java` / `LabXX*Test.java` 就行。
- **关于 `record` 语法**：仓库里装数据的简单载体（如 `PaymentRequest`、`PaymentReceipt`）使用了 Java 16+ 的 `record` 写法，例如 `public record PaymentRequest(String channel, String orderId, double amount, boolean vipUser) {}`。把它当成“**编译器自动帮你生成了字段、全参构造器、getter（不带 `get` 前缀，如 `request.amount()`）和 `toString()` 的不可变数据类**”即可。

---

## 四阶由浅入深通关路线

### 第 1 阶：打破畏惧，先摸到“隔离变化”的手感（推荐 2～3 天）

**目标**：别一上来背 23 个名词，先用最熟悉的「支付 & 运费」把“为什么代码会改不动 → 怎么靠接口和组合拆开”亲手跑通一遍。

| 通关顺序 | 实验入口 | 对应文章 | 这一步要吃透什么 |
|---|---|---|---|
| 1 | [`00-design-principles / p01_opening`](../00-design-principles/src/main/java/com/designpatterns/fromzero/principles/p01_opening/README.md) | `#01` 开篇 | 亲眼看到“加一个先用后付”为什么会撞死在 47 个 `if-else` 上，以及“抽象 + 组合”如何零修改扩展 |
| 2 | [`00-design-principles / p02_principles`](../00-design-principles/src/main/java/com/designpatterns/fromzero/principles/p02_principles/README.md) | `#02` 七大设计原则 | 先看 `srp_ocp_dip_isp`（日常最高频 4 条），再看 `lsp_lod_carp`（重点跑一遍膨胀券倒赚 `-20.0` 元的资损测试！） |
| 3 | [`03-behavioral / p15_strategy`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p15_strategy/README.md) | `#15` 策略模式 | 行为型里最容易上手的模式：把运费算法从 `if-else` 里请出来 |
| 4 | [`01-creational / p04a_simple_factory`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p04a_simple_factory/README.md) → [`p04b_factory_method`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p04b_factory_method/README.md) | `#04` 工厂上下 | 理解“策略管怎么算，工厂管选哪个”，以及简单工厂如何演进为工厂方法 |
| 5 | [`03-behavioral / p16_template_method`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p16_template_method/README.md) | `#16` 模板方法 | 和策略对照看：换整套算法用策略，骨架不变只换局部步骤用模板方法 |

> **第 1 阶通关检验**：去做 [`05-refactor-katas / kata01_payment_strategy`](../05-refactor-katas/src/main/java/com/designpatterns/fromzero/katas/kata01_payment_strategy/README.md) 和 [`kata02_liskov_coupon`](../05-refactor-katas/src/main/java/com/designpatterns/fromzero/katas/kata02_liskov_coupon/README.md)，不偷看 `reference/` 把红灯改成绿灯！

---

### 第 2 阶：吃透日常开发 & 面试最高频的 9 个核心模式（推荐 1 周）

**目标**：覆盖 80% 真实业务开发与 Spring 框架源码中高频出现的模式。

| 组别 | 推荐顺序 | 核心看点（顺手记一个防坑点） |
|---|---|---|
| **对象创建防坑** | [`p03_singleton`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p03_singleton/README.md) → [`p06_builder`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p06_builder/README.md) → [`p07_prototype`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p07_prototype/README.md) | 单例看 DCL + 枚举 + **别在单例里放可变状态**；建造者治 16 参数传反；原型看**浅拷贝共享 List** |
| **四个“包一层”连读** | [`p08_adapter`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p08_adapter/README.md) → [`p09_decorator`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p09_decorator/README.md) → [`p10_proxy`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p10_proxy/README.md) → [`p11_facade`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p11_facade/README.md) | 连着读这 4 个！记住**结构都像“包一层”，核心靠意图分**：翻译 / 叠加 / 管控 / 收口 |
| **流程与解耦三剑客** | [`p17_observer`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p17_observer/README.md) → [`p18_chain`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p18_chain/README.md) → [`p20_state`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p20_state/README.md) | 广播解耦（观察者）、可中断关卡（责任链）、状态自流转治错别字（状态模式） |

> **第 2 阶通关检验**：完成剩下 3 道 Kata——[`kata03_order_builder`](../05-refactor-katas/src/main/java/com/designpatterns/fromzero/katas/kata03_order_builder/README.md)、[`kata04_checkout_chain`](../05-refactor-katas/src/main/java/com/designpatterns/fromzero/katas/kata04_checkout_chain/README.md)、[`kata05_order_state`](../05-refactor-katas/src/main/java/com/designpatterns/fromzero/katas/kata05_order_state/README.md)，让 5 道 Kata 的 `-Pverify-starter` 全部变绿！

---

### 第 3 阶：补齐 23 种模式完整视野（推荐 1 周）

**目标**：这些模式在日常 CRUD 里出场率略低，但遇到对应场景就是降维打击；**理解“防哪种变化、何时别用”比背写法更重要**。

- **创建型补齐**：[`p05_abstract_factory`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p05_abstract_factory/README.md)（一族配套对象防混搭）
- **结构型补齐**：[`p12_bridge`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p12_bridge/README.md)（两维度乘法变加法） → [`p13_composite`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p13_composite/README.md)（树形递归统一） → [`p14_flyweight`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p14_flyweight/README.md)（共享内部状态防 OOM）
- **行为型补齐**：[`p19_command`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p19_command/README.md)（改价撤销） → [`p22_iterator`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p22_iterator/README.md)（统一遍历与 fail-fast） → [`p23_mediator`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p23_mediator/README.md)（网状改星型） → [`p25_memento`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p25_memento/README.md)（不破封装存快照） → [`p24_visitor`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p24_visitor/README.md)（全系列最烧脑的双重分派，建议打断点单步跟！） → [`p29_interpreter`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p29_interpreter/README.md)（诚实看懂语法树与为何慎用）

---

### 第 4 阶：融会贯通——从“会写”跃迁到“会选、敢不用”（最值钱的一阶！）

**目标**：把孤立的 23 个模式连成一整套工程判断力，这是本仓库区别于普通教程的灵魂所在。

1. **双胞胎辨析**：[`04-synthesis-labs / lab01_strategy_vs_state`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab01_strategy_vs_state/README.md)（策略听外面 vs 状态管下家）
2. **四个“包一层”叠罗汉实战**：[`04-synthesis-labs / lab02_four_wrappers`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab02_four_wrappers/README.md)（在 IDE 里单步调试一层层剥洋葱）
3. **王牌实验——同一需求，约束一变架构跳变**：[`04-synthesis-labs / lab03_constraint_architectures`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab03_constraint_architectures/README.md)（观察者 → 责任链 → 管道 → Saga 逆序补偿）
4. **反过度设计防手痒**：[`04-synthesis-labs / lab04_overengineering`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab04_overengineering/README.md)（亲眼对比 30 行朴素解析 vs 9 个类 150 行“模式博物馆”）
5. **现代 Java 8～21 演进视角**：[`06-modern-java21`](../06-modern-java21/README.md)（看懂 Lambda、`record`、`sealed` + `switch` 模式匹配干掉了哪些样板类，又有哪些红线必须回头写类）
6. **收藏与复盘**：遇到实际业务卡壳时，直接翻 **[23 模式速查表（从麻烦找模式）](CHEATSHEET_23.md)**；面试前刷一遍 **[设计模式面试 20 问](INTERVIEW_QA.md)**。

---

## 每个实验推荐的「4 步精读法」

打开任何一个模式目录，按这 4 步走一遍，吸收率远高于直接通读代码：

1. **先读该目录的 `README.md`**：花 2 分钟搞懂“线上出了什么事故”。
2. **先看 `before/` + 跑 `before_*` 单测**：亲眼看到坏代码为什么会炸（建议打个断点看一眼出错现场）。
3. **再看 `after/` + 跑 `after_*` 单测**：只盯住标了注释的关键行，问自己一句：**“原来的雷，具体是被哪一行改动拆掉的？”**
4. **合上代码，答完 `README.md` 末尾的「合上代码自检一问」**：能用自己的大白话讲清楚，这一篇就真正变成你的了。
