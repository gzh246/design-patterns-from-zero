# 架构与开源方案决策蓝图（Decision Blueprint）

本文档记录 `design-patterns-from-zero` 在启动阶段的总体执行策略以及 **A3（覆盖范围与编号对齐）**、**A4（内容开源策略与公众号引流边界）**、**A5（高价值增值项 ROI 与分期）** 三个关键架构决策及其权衡依据。

---

## 1. 执行策略（Execution Strategy）

### 备选方案
1. **仅输出设计蓝图与模块骨架（Blueprint-only）**：先交付规划文档和空目录骨架，不写具体测试和增值实验。
   - *否定理由*：无法满足可运行的 `mvn test` Before/After 实验验证要求，也无法验证 Kata、Java 21 和 CI 的真实可用性。
2. **蓝图与完整工程一步到位（Blueprint + Full Build）**：在 `docs/DECISION_BLUEPRINT.md` 完整记录决策权衡的同时，直接建成包含全量代码、JUnit 5 测试、CI 和增值模块的完整可运行工程。

### 最终决策
采用 **方案 2（Blueprint + Full Build）**，保证开源仓库克隆即可跑通全部实验与验收。

---

## 2. A3：覆盖范围与结构编号对齐（Coverage & Alignment）

### 2.1 覆盖范围决策（Coverage Phasing）
- **方案 A（核心 8–10 个高频模式优先）**：开发速度快，但会与《从零吃透设计模式》全系列 43 篇内容以及 `番外4` 23 模式速查表产生断层，工程完整度不足。
- **方案 B（全量 23 种 GoF 模式 + 七大原则 + 综合辨析实验）**：因为采用纯 Java 17 + JUnit 5（无数据库、缓存、Spring 容器启动开销），23 个模式全部编入 Maven 构建的编译与单测总耗时仅数秒。

**决策**：**一期实现全量 23 种 GoF 模式 + 基础原则 + 综合对比实验**：
- `00-design-principles`：`#01` 开篇痛点 + `#02` 七大设计原则
- `01-creational`：5 种创建型模式（6 个实验含简单工厂与工厂方法）
- `02-structural`：7 种结构型模式
- `03-behavioral`：11 种行为型模式（含 `番外1` 解释器模式补齐第 23 种）
- `04-synthesis-labs`：4 个综合对比实验（`#18`/`#21`/`#26`/`#27`/`番外3`）

### 2.2 编号对齐策略（Structural Alignment）
- **方案 A（按参考书章节 `Ch.1`–`Ch.11` 组织）**：打破公众号“由浅入深、从高频到低频”的叙事顺序，且参考书缺少单例、抽象工厂、备忘录、策略 vs 状态及解释器。
- **方案 B（扁平按公众号 `#01`–`#28` 排列）**：失去 GoF 三大分类（创建型/结构型/行为型）的工程直觉，不利于 GitHub Java 开发者检索。
- **方案 C（双轴对齐：GoF 一级模块 + 公众号编号包名 + 双向索引表）**：
  - 一级 Maven 模块采用标准教学/GoF 分类：`00-design-principles`、`01-creational`、`02-structural`、`03-behavioral`、`04-synthesis-labs`、`05-refactor-katas`、`06-modern-java21`。
  - 包名显式携带公众号篇号前缀：`p01_opening`、`p02_principles`、`p03_singleton` ... `p25_memento`、`p29_interpreter`。
  - 在 `docs/ARTICLE_MAPPING.md` 维护“公众号编号 ↔ 篇名 ↔ 参考书《贯穿设计模式》（伟山育琪）章节 ↔ Maven 模块与包路径”的完整双向映射，并显式说明两处差异：
    1. `#09` 装饰器（书 `Ch.7`）与 `#10` 代理（书 `Ch.8`）的实际写作与代码顺序调整，使“适配器→装饰器→代理→门面”四个“包一层”模式连续呈现；
    2. `#02` 七大设计原则本地拆为 `上`/`下` 两份 Markdown，线上合并群发为单篇 `#02`。

**决策**：采用 **方案 C（双轴对齐）**。

---

## 3. A4：内容开源粒度与公众号引流边界（Content Open-Sourcing）

### 备选方案
1. **将 43 篇原文 Markdown 整篇搬运进仓库**：直接分流公众号「我爱吃薯条111」的阅读与关注转化，同时引入约 500KB 偏重叙事的散文，削弱与原书及公众号的体验边界。
2. **仅放纯代码与外部链接**：GitHub 访客离开公众号后难以看懂事故背景、Before 痛点和为什么这么重构，学习体验断裂。
3. **高密度“事故实验室 README” + 速查/面试参考页 + 公众号深读入口**：
   - 每个模式目录下提供精炼的 `README.md`（固定 5 段：1. 线上事故现场；2. Before 反例与测试锚点；3. After 重构设计与 Mermaid 图；4. 何时别用 / 避坑红线；5. 完整故事与老陈对话入口 → 公众号 `我爱吃薯条111`）。
   - `docs/` 仅沉淀工具性索引与速查文档（`CHEATSHEET_23.md`、`INTERVIEW_QA.md`、`ARTICLE_MAPPING.md`、`DECISION_BLUEPRINT.md`）。
   - `docs/assets/` 仅引入 3 张核心配图（`封面图.png`、`07-浅拷贝示意图.png`、`番外4-23种设计模式速查表-一图流.png`）。
   - **严格隔离**：绝不复制公众号连载原文、本地发布脚本或任何私密配置与环境变量文件。

### 最终决策
采用 **方案 3**，兼顾开源仓库的高信噪比工程可读性与公众号的订阅留存。

---

## 4. A5：增值项 ROI 评估与分期决策（Value-Add ROI & Phasing）

| 候选增值项 | 决策 | ROI 与维护成本分析 |
|---|---|---|
| **`05-refactor-katas`（5 道电商重构 Kata）** | **本期实现** | **最高学习 ROI**。把“看懂”变成“动手改对”：每题提供含刻意坏味道的 `starter/`、标准解 `reference/` 与共享黑盒业务契约测试，默认 `mvn test` 通过 `*ReferenceAcceptanceTest` + `*StarterSmellTest`，学员可通过 `-Pverify-starter` 检验自己的 `starter/` 重构结果。零额外依赖。 |
| **Mermaid 结构图 / 时序图** | **本期实现** | GitHub 原生渲染，彻底规避公众号规划中记录的 ASCII 字符图混排错位问题，零构建成本，重点覆盖复杂模式（`p09_decorator`、`p10_proxy`、`p12_bridge`、`p18_chain`、`p20_state`、`p24_visitor`）及 `04-synthesis-labs`。 |
| **GitHub Actions CI（JDK 17 & 21 双版本验证）** | **本期实现** | 约 45 行 YAML，维护成本极低但工程作品集信号极强：同时验证 JDK 17 默认构建（`00`–`05`）、JDK 21 全量构建（含 `06-modern-java21`）以及零 MySQL/Redis/H2/Spring/Lombok 的纯栈依赖检查。 |
| **`06-modern-java21`（Java 21 现代模式演进）** | **本期实现（Profile 隔离）** | 紧扣 `番外6` 的 `sealed` + `record` + `switch` 模式匹配及 Lambda 边界。通过根 `pom.xml` 的 `<profile><id>java21</id><activation><jdk>[21,)</jdk></activation></profile>` 隔离，保证 JDK 17 环境运行 `mvn test` 绝对安全（退出码 `0`），JDK 21 环境自动或通过 `-Pjava21` 编译并运行全部 Java 21 测试。 |
| **Astro / Starlight 静态文档站（`site/`）** | **延后至 Phase 2** | 需引入 `npm install`（约 150MB `node_modules`）与前端构建链维护，且当前 `#03上`–`#28下` 公众号线上链接尚未全部回填；Phase 1 使用 GitHub 原生 Markdown + Mermaid + `docs/assets/` 长图已可零维护成本满足全部阅读需求。 |

---

## 5. 技术栈与安全红线约束（R2 & R3）

1. **纯净运行栈**：根工程与所有子模块统一使用 **Java 17（`maven.compiler.release=17`，仅 `06-modern-java21` 覆写为 `21`） + Maven 3.9.7 + JUnit 5.10.2**，强制绑定 UTF-8 编码避免 Windows GBK 控制台乱码，零数据库/缓存/框架依赖。
2. **事故复现确定性**：所有 `before_*` 测试通过正常 JUnit 5 断言证明缺陷确实发生（例如确定性多线程屏障复现单例击穿、资损负数扣款复现等），确保 `mvn -B test` 稳定退出码为 `0` 且 `0` 跳过、`0` 脆弱重试。
3. **隔离与凭证安全**：与本地私密写作工作区完全隔离，仓库内绝不包含任何凭证、密钥或本地环境变量文件。
