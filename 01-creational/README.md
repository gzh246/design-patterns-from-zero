# 01-creational：创建型设计模式实验室

> 对应公众号 **「我爱吃薯条111」** 系列 **`#03（上/下）` 至 `#07`**：把“怎么造对象”的事故现场拆给你看。

本模块覆盖全部 **5 种 GoF 创建型设计模式 + 简单工厂**，每个包均包含 **Before（线上事故/反例代码）**、**After（重构方案）**、**实验 `README.md`** 以及可一键运行的 **JUnit 5 对照测试**。

## 实验目录

| 包路径 | 对应文章 | 线上事故 / 痛点 | 核心重构思路 |
|---|---|---|---|
| [`p03_singleton`](src/main/java/com/designpatterns/fromzero/creational/p03_singleton/README.md) | `#03（上/下）` 单例模式 | 半夜并发下懒汉连接池被造出多个实例，开出 >50 条连接打挂数据库；反射/序列化后门；Spring 单例存可变状态串用户 | `DCL + volatile`、静态内部类 `Holder`、枚举单例（免疫反射/序列化）、无状态服务 |
| [`p04a_simple_factory`](src/main/java/com/designpatterns/fromzero/creational/p04a_simple_factory/README.md) | `#04（上）` 简单工厂 | 上线“数字人民币”只改下单分支、漏改退款/对账分支导致线上退款报错 | 用 `PaymentFactory` 把“创建对象”和“使用对象”分离收口 |
| [`p04b_factory_method`](src/main/java/com/designpatterns/fromzero/creational/p04b_factory_method/README.md) | `#04（下）` 工厂方法 | 渠道频繁新增时，简单工厂违背开闭原则，每加一次都要修改核心 `if-else` | 把工厂抽象为 `PayFactory` 接口，一类一工厂，新增渠道零修改老代码 |
| [`p05_abstract_factory`](src/main/java/com/designpatterns/fromzero/creational/p05_abstract_factory/README.md) | `#05` 抽象工厂 | 三个独立工厂手动传 `theme` 参数，手滑传错造出“深色按钮/弹窗 + 亮色输入框”混搭页面 | `ThemeFactory` 整族交付，保证同一页面组件必定来自同一主题族 |
| [`p06_builder`](src/main/java/com/designpatterns/fromzero/creational/p06_builder/README.md) | `#06` 建造者模式 | 16 参数 `Order` 构造函数把 `productId` 与 `stock`、`phone` 与 `address` 传反致超卖/错发；setter 留下半成品与可变漏洞 | `Order.Builder` 命名链式构建 + `build()` 统一质检 + `final` 不可变成品 |
| [`p07_prototype`](src/main/java/com/designpatterns/fromzero/creational/p07_prototype/README.md) | `#07` 原型模式 | 大促优惠券 `super.clone()` 浅拷贝共享 `applicableSkuIds` 列表，改一张券串掉所有券 | 深拷贝（拷贝构造/独立集合复制/序列化深拷贝）彻底隔离引用字段 |

## 运行本模块测试

```bash
mvn -B -f 01-creational/pom.xml test
```

或从仓库根目录运行：

```bash
mvn -B -pl 01-creational test
```
