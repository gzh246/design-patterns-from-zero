# 00-design-principles：开篇痛点与七大设计原则

> 对应公众号系列 **`#01 | 开篇：为什么你写的代码总是改不动？`** 与 **`#02 | 七大设计原则（线上合订版）`**。

本模块是全系列故事线的起点：

1. **`p01_opening`（#01 开篇）**：复现 1,600 行、400 行方法、47 个 `if-else` 的老旧支付模块为何不敢改、为何加一个“先用后付”要改 8 个地方；再展示如何用“隔离变化（抽象 + 组合）”把支付骨架和具体渠道拆开。
2. **`p02_principles`（#02 七大设计原则）**：用真实代码 review 反例与生产资损事故，一次性把 **SRP、OCP、DIP、ISP、LSP、LoD、CARP** 七条原则的边界刻清楚——包含最经典的 **“膨胀券让用户不花钱还倒赚 20 块（100.0 → 120.0）”** 里氏替换资损复现。

## 目录结构

- [`p01_opening/README.md`](src/main/java/com/designpatterns/fromzero/principles/p01_opening/README.md) — 开篇支付重构实验
- [`p02_principles/README.md`](src/main/java/com/designpatterns/fromzero/principles/p02_principles/README.md) — 七大设计原则对照实验

## 运行本模块测试

```bash
mvn -B -pl 00-design-principles test
```
