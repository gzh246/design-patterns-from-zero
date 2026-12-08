# 从零吃透设计模式（Design Patterns from Zero）

[![CI](https://github.com/gzh246/design-patterns-from-zero/actions/workflows/ci.yml/badge.svg)](https://github.com/gzh246/design-patterns-from-zero/actions/workflows/ci.yml)
![Java 17 & 21](https://img.shields.io/badge/Java-17%20%26%2021-orange)
![Zero External Deps](https://img.shields.io/badge/Dependencies-Pure%20Java%20%2B%20JUnit%205-brightgreen)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

![从零吃透设计模式封面](docs/assets/封面图.png)

> **一个「电商事故实验室」风格的 Java 设计模式开源配套仓库**  
> 对应公众号 **「我爱吃薯条111」** 原创连载系列 **《从零吃透设计模式》**（全系列 43 篇图文 / 23 种 GoF 设计模式 + 7 大设计原则 + 综合对比实验 + 5 道重构 Kata + Java 21 现代演进）。

---

## 为什么做这个仓库？

市面上的设计模式代码大多长这样：定义个 `Animal`、`Shape`、`Duck`，打印两句 `System.out.println("嘎嘎叫")`，看完依然不知道项目里什么时候该用、不用会炸出什么线上事故。

这个仓库把整个系列重构为**可运行、可复现事故的电商实验室**：

- **先看事故（Before）**：每个模式先用 JUnit 5 测试把“不这么写会出的真问题”跑出来——并发击穿数据库连接池、16 个参数的 `Order` 构造函数传反导致超卖、膨胀券算成 `-20.0` 元让用户倒赚余额、浅拷贝篡改模板优惠券、`"已支付"` 写成 `"己支付"` 导致未付款发货……
- **再看重构（After）**：再用重构后的代码与测试证明新架构如何把变化隔离掉、加新需求时旧代码一行不动。
- **零外部依赖，开箱即跑**：纯 **Java 17 + Maven + JUnit 5**，不依赖 MySQL、Redis、H2、Spring 或 Lombok，克隆下来一条 `mvn test` 几秒跑完全部验证。

---

## 写在代码前面

这套代码，是从一个 1600 行的支付类开始的。

那天快下班了，我盯着屏幕里 47 个 `if-else` 发呆，中间还夹着一行两年前的注释：“先这样，后面再优化”。

组里的老陈端着他那只泡到发白的茶杯路过，探头看了一眼，顺手拉过旁边一把空凳子坐了下来。他没急着提什么设计模式，先抿了口凉茶，慢悠悠说了句：“我刚工作那会儿比你还惨，把 `"已支付"` 敲成 `"己支付"`，货发出去两百单才发现。”

停了两秒，他把杯子往桌上一放：

“先别急着改。你先看一眼，这堆代码里，以后最可能变的是哪一块？”

后面这二十几个实验，基本都是这样——先还原一个真会出事的现场，再一点点拆干净。仓库里留着跑得起来的代码；看累了想歇口气，也可以翻两页 [茶水间小日常](docs/TEA_BREAK.md)。这些加班和重构背后的完整故事，都慢慢记在公众号 **「我爱吃薯条111」** 里。

---

## 快速开始（Quickstart）

### 环境要求

- **默认构建**：JDK 17+（推荐 OpenJDK 17 LTS） + Maven 3.9+
- **Java 21 现代特性模块**：JDK 21+（可选，通过 Maven Profile 自动激活或 `-Pjava21` 手动启用）

### 运行全部 Before/After 实验测试（JDK 17）

```bash
git clone https://github.com/gzh246/design-patterns-from-zero.git
cd design-patterns-from-zero
mvn -B test
```

> 默认执行 `00-design-principles` 至 `05-refactor-katas` 共 6 个模块的全部测试，**0 失败、0 跳过**。  
> 所有 `before_*` 测试断言“事故确实会发生”，所有 `after_*` 测试断言“重构后缺陷消除且满足开闭扩展”。  
> 🔰 **新手第一次打开仓库？** 强烈建议先花 2 分钟看 **[从零到一：4 阶通关学习路线图](docs/LEARNING_PATH.md)**（含如何单跑单个测试、分阶通关顺序、以及学习时可先忽略的 `acceptance/` 仓库自检套件说明）。

### 运行包含 Java 21 现代模式演进的全量测试（JDK 21）

```bash
mvn -B -Pjava21 test
```

### 动手练重构 Kata（`05-refactor-katas`）

想自己动手把 `starter/` 里的烂代码重构成好代码？运行 Kata 验收模式（默认情况下 `starter` 故意未通过业务契约）：

```bash
mvn -pl 05-refactor-katas test -Pverify-starter
```

重构 `05-refactor-katas` 中对应 `kataXX/starter/` 后再次执行上述命令，直到全部黑盒业务契约变绿。

---

## 模块导航图

| 模块 | 覆盖范围 | 对应系列篇目 | 核心看点 |
|---|---|---|---|
| [`00-design-principles`](00-design-principles/README.md) | 开篇痛点 + 7 大设计原则 | `#01`, `#02上/下` | 支付模块 `if-else` 痛点、`InflationCoupon` 资损 `-20` 元、SRP/OCP/DIP/ISP/LSP/LoD/CARP |
| [`01-creational`](01-creational/README.md) | 5 种创建型模式（6 个实验） | `#03上/下`, `#04上/下`, `#05`, `#06`, `#07` | 多线程击穿连接池、枚举防反射、简单/方法/抽象工厂、16 参 Builder、浅拷贝共享列表 |
| [`02-structural`](02-structural/README.md) | 7 种结构型模式 | `#08`–`#14` | 顺心达物流适配、装饰器叠加、静态/JDK 动态代理、门面、支付×渠道桥接、分类树组合、地图图标享元 |
| [`03-behavioral`](03-behavioral/README.md) | 11 种行为型模式 | `#15`–`#20`, `#22`–`#25`, `番外1` | 策略/模板/观察者兑现 `#01` 支付重构、责任链、撤销改价、状态防错字、迭代器、中介者、双分派访问者、备忘录、DSL 解释器 |
| [`04-synthesis-labs`](04-synthesis-labs/README.md) | 4 个综合辨析实验 | `#18`, `#21`, `#26上/下`, `#27上/下`, `番外3` | 策略 vs 状态、四个“包一层”、**同一段代码约束一变架构大不同（观察者/责任链/管道/Saga）**、过度设计反例 |
| [`05-refactor-katas`](05-refactor-katas/README.md) | 5 道实战重构 Kata | 实战训练 | `starter` vs `reference` + 独立黑盒契约测试 |
| [`06-modern-java21`](06-modern-java21/README.md) | Java 8–21 现代模式演进 | `番外6` | Lambda 替代策略/模板及红线、`sealed` + `record` + `switch` 模式匹配替代访问者 |

---

## 文档与速查工具箱

- **[从零到一：新手 4 阶通关学习路线图](docs/LEARNING_PATH.md)** — 新手推荐第一站：从直觉破冰、高频 9 模式、完整视野到 Kata 动手内化，附 IDEA/命令行单跑指南
- **[23 种设计模式速查表（从麻烦找模式 + 一图流长图）](docs/CHEATSHEET_23.md)** — 对应 `番外4` 与 `#28`，附高清竖版海报 [`番外4-23种设计模式速查表-一图流.png`](docs/assets/番外4-23种设计模式速查表-一图流.png)
- **[设计模式面试 20 问精选](docs/INTERVIEW_QA.md)** — 对应 `番外5上/下`，每题含“考官怎么问 → 30 秒答法 → 高频踩坑 → 代码直达”
- **[全系列 43 篇图文 ↔ 书目章节 ↔ 代码包双向索引](docs/ARTICLE_MAPPING.md)** — 含 `番外2` Spring 源码模式对照及 `#09`/`#10` 顺序调整说明
- **[茶水间小日常](docs/TEA_BREAK.md)** — 看代码累了歇口气：2021 年的那行 TODO、老陈的旧茶杯、凌晨两点的热汤面
- **[架构决策蓝图（A3 / A4 / A5 权衡记录）](docs/DECISION_BLUEPRINT.md)** — 解释本仓库的技术选型、内容边界与分期策略

---

## 核心总纲

> **23 种设计模式，本质上只做一件事：隔离变化。**  
> **隔离靠的两招：抽象（接口） + 组合（持有对象）。**

---

## 追更与完整故事线

本仓库聚焦**事故复现、可运行代码、测试验证与结构图**；每次事故背后完整的排查故事与工位日常，均连载于个人公众号：

- **公众号**：**`我爱吃薯条111`**
- **全系列连续阅读合集（一键从 `#01` 追到 `#28下`）**：[📖 点击进入公众号《从零吃透设计模式》合集](https://mp.weixin.qq.com/mp/appmsgalbum?__biz=MzE5MTAzMTQxNw==&action=getalbum&album_id=4517394922957864966#wechat_redirect)
- **精选单篇直达**：
  - [`#01 | 开篇：为什么你写的代码总是改不动？`](https://mp.weixin.qq.com/s/euMaK763fUUHYIzTPtRXHg)
  - [`#02 | 七大设计原则（线上合订版）`](https://mp.weixin.qq.com/s/8hfngOQGpiIwJEb317LvMA)
  - [`#27上 | 约束决定模式`](https://mp.weixin.qq.com/s/onAMIsADu__-pNjwIV65fQ) · [`#27下 | 决策四步法`](https://mp.weixin.qq.com/s/dqfcKovozsMO53kSlrXW8A)
  - [`#28上 | 隔离变化`](https://mp.weixin.qq.com/s/7KN_Hs-wBtyihuQmYH36uA) · [`#28下 | 系列告别`](https://mp.weixin.qq.com/s/In3hjKZVwF8TmEf5spl6VA)
- 全部 35 篇直达链接及 `番外1`–`番外6` 目录详见 [全系列篇目索引](docs/ARTICLE_MAPPING.md)（各模式目录下的 `README.md` 文末也均已附上对应原文直达链接）。

欢迎在微信搜索关注 **「我爱吃薯条111」**，把故事和代码对照着看，效果翻倍。
