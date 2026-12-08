# 全系列篇目 ↔ 参考书章节 ↔ 代码包双向映射表

本仓库与公众号 **「我爱吃薯条111」** 原创连载 **《从零吃透设计模式》**（共 **43 份本地 Markdown 稿件**，对应 **42 个微信推送槽位**）以及参考书籍《贯穿设计模式——用一个电商项目详解设计模式》（伟山育琪）保持精确映射。

---

## 1. 重要对齐说明（必读）

1. **`#02 七大设计原则` 线上合订版说明**：
   - 本地原稿拆为 `02-七大设计原则-上.md`（SRP / OCP / DIP / ISP）与 `02-七大设计原则-下.md`（LSP / LoD / CARP）；
   - 公众号线上推送时合并为单篇 **`#02 | 七大设计原则`**（线上直达链接：<https://mp.weixin.qq.com/s/8hfngOQGpiIwJEb317LvMA>）。
   - 仓库内 `00-design-principles` 下的 `p02_principles` 保留 `srp_ocp_dip_isp/` 与 `lsp_lod_carp/` 两个子包，分别对应上下篇的全部反例与重构代码。

2. **`#09 装饰器` 与 `#10 代理` 顺序调整说明**：
   - 在参考书目录规划与 `Java设计模式系列规划.md` 第九节的早期旧表中，曾暂列 `09 -> 代理(第8章)`、`10 -> 装饰器(第7章)`；
   - 实际成稿与发布（见 `Java设计模式系列规划.md` 第四节及 `publish-status.yaml`）刻意将 **`#09 装饰器模式`（对应书 Ch.7）** 调整到 **`#10 代理模式`（对应书 Ch.8）** 之前，使 **#08 适配器 → #09 装饰器 → #10 代理 → #11 门面** 四个“包一层”模式连续出现，方便 `#26` 横向辨析。
   - 本仓库严格以实际成稿与发布编号为准：`p09_decorator` 对应 `#09`（Ch.7），`p10_proxy` 对应 `#10`（Ch.8）。

3. **发布状态说明**：
   - **微信全系列连续阅读合集**：[《从零吃透设计模式》合集直达](https://mp.weixin.qq.com/mp/appmsgalbum?__biz=MzE5MTAzMTQxNw==&action=getalbum&album_id=4517394922957864966#wechat_redirect)；
   - `#01`–`#28下`（共 35 篇主线正文）均已群发上线，下表已全部收录公众号永久原文直达链接；
   - `番外1`–`番外6`（共 7 篇）已备稿就绪，将随公众号推送进度陆续补齐直达链接。

---

## 2. 全量 43 份稿件双向映射总表

| 微信槽位 | 本地原稿文件名（私密源库只读） | 主题 / 事故场景 | 公众号状态 & 链接 | 参考书章节（伟山育琪） | 仓库 Maven 模块 & 包路径 |
|---|---|---|---|---|---|
| `#01` | `01-开篇-为什么你写的代码总是改不动.md` | 开篇：1600行400行方法47个if-else支付模块痛点 | Published ([阅读原文](https://mp.weixin.qq.com/s/euMaK763fUUHYIzTPtRXHg)) | Ch.1 | `00-design-principles` (`p01_opening`) |
| `#02` (上) | `02-七大设计原则-上.md` | 七大原则：SRP / OCP / DIP / ISP | Published 合订 ([阅读原文](https://mp.weixin.qq.com/s/8hfngOQGpiIwJEb317LvMA)) | Ch.1 | `00-design-principles` (`p02_principles.srp_ocp_dip_isp`) |
| `#02` (下) | `02-七大设计原则-下.md` | 七大原则：LSP(膨胀券资损-20元) / LoD / CARP | Published 合订 ([阅读原文](https://mp.weixin.qq.com/s/8hfngOQGpiIwJEb317LvMA)) | Ch.1 | `00-design-principles` (`p02_principles.lsp_lod_carp`) |
| `#03上` | `03-单例模式-上.md` | 单例：半夜连接池被打挂（懒汉/加锁/DCL+volatile/内部类/饿汉） | Published ([阅读原文](https://mp.weixin.qq.com/s/0tdN-lUf1HgiphClEl-CNQ)) | 补充（书中缺失） | `01-creational` (`p03_singleton`) |
| `#03下` | `03-单例模式-下.md` | 单例：反射/序列化后门、枚举单例与状态坑 | Published ([阅读原文](https://mp.weixin.qq.com/s/BuYiizDAIqqP0YgVlTiLnQ)) | 补充（书中缺失） | `01-creational` (`p03_singleton`) |
| `#04上` | `04-工厂模式-上-简单工厂.md` | 简单工厂：上线数字人民币漏改创建分支 | Published ([阅读原文](https://mp.weixin.qq.com/s/ZDjqFXZy0AszMrMPDqmekg)) | Ch.5 | `01-creational` (`p04a_simple_factory`) |
| `#04下` | `04-工厂模式-下-工厂方法.md` | 工厂方法：当简单工厂撞上开闭原则 | Published ([阅读原文](https://mp.weixin.qq.com/s/a4ePNuNq3PfZ7Nebaz2jow)) | Ch.5 | `01-creational` (`p04b_factory_method`) |
| `#05` | `05-抽象工厂.md` | 抽象工厂：深色/浅色主题组件成套防混搭 | Published ([阅读原文](https://mp.weixin.qq.com/s/bDh5acNiH-CUPFPEgySpJg)) | 补充（书中缺失） | `01-creational` (`p05_abstract_factory`) |
| `#06` | `06-建造者模式.md` | 建造者：16参数Order构造函数传反致超卖 | Published ([阅读原文](https://mp.weixin.qq.com/s/zUdHjpWFvctCPRrus5C2WQ)) | Ch.8 | `01-creational` (`p06_builder`) |
| `#07` | `07-原型模式.md` | 原型：大促优惠券浅拷贝共享列表坑 vs 深拷贝 | Published ([阅读原文](https://mp.weixin.qq.com/s/1_LExXBY1pJ6tjk4ZvEPyg)) | Ch.8 | `01-creational` (`p07_prototype`) |
| `#08` | `08-适配器模式.md` | 适配器：对接顺心达物流SDK (`SunxindaClient`) | Published ([阅读原文](https://mp.weixin.qq.com/s/TD7ga1dyGmaqbq-B7NGQ8Q)) | Ch.2 | `02-structural` (`p08_adapter`) |
| `#09` | `09-装饰器模式.md` | 装饰器：短信/邮件/推送通知类爆炸 vs 自由叠加 | Published ([阅读原文](https://mp.weixin.qq.com/s/0PmCmHqFVuTR-QoSjuD2Vw)) | Ch.7（顺序由09→10调优） | `02-structural` (`p09_decorator`) |
| `#10上` | `10-代理模式-上-静态代理.md` | 静态代理：订单服务权限校验与审计看门人 | Published ([阅读原文](https://mp.weixin.qq.com/s/sawfdBcevoSFz4OEaKTaeQ)) | Ch.8（顺序由09→10调优） | `02-structural` (`p10_proxy`) |
| `#10下` | `10-代理模式-下-动态代理.md` | 动态代理：JDK `InvocationHandler` 一份门卫套所有 | Published ([阅读原文](https://mp.weixin.qq.com/s/CBKAnF_bW__194ikG6LlIg)) | Ch.8 | `02-structural` (`p10_proxy`) |
| `#11` | `11-门面模式.md` | 门面：`OrderFacade` 收口库存/支付/物流/积分 | Published ([阅读原文](https://mp.weixin.qq.com/s/N4-vJMZ6b3gsQPxByIBKOA)) | Ch.5 | `02-structural` (`p11_facade`) |
| `#12` | `12-桥接模式.md` | 桥接：支付模式(即时/分期/预授权)×渠道(支付宝/微信)乘法变加法 | Published ([阅读原文](https://mp.weixin.qq.com/s/5-uNJuUwO6wkohe2wb_scQ)) | Ch.2 | `02-structural` (`p12_bridge`) |
| `#13` | `13-组合模式.md` | 组合：商品分类树 `CatalogNode` (`Category` & `Product`) | Published ([阅读原文](https://mp.weixin.qq.com/s/8ZT8vaIpHaA-zMrzSDAnvw)) | Ch.3 | `02-structural` (`p13_composite`) |
| `#14` | `14-享元模式.md` | 享元：海量订单地图图标 `MarkerIcon` 共享防OOM | Published ([阅读原文](https://mp.weixin.qq.com/s/6tBK2LLbhfr5JtfQfzDYRw)) | Ch.5 | `02-structural` (`p14_flyweight`) |
| `#15` | `15-策略模式.md` | 策略：运费计算/支付方式告别一屏幕 `if-else` | Published ([阅读原文](https://mp.weixin.qq.com/s/ybTk7kKT8P76hOndfKkx8w)) | Ch.5 | `03-behavioral` (`p15_strategy`) |
| `#16` | `16-模板方法模式.md` | 模板方法：`AbstractPayService` 统一支付骨架 | Published ([阅读原文](https://mp.weixin.qq.com/s/3bkl7Cr0W2mWMidhVbaxew)) | Ch.10 | `03-behavioral` (`p16_template_method`) |
| `#17` | `17-观察者模式.md` | 观察者：支付成功事件广播（扣库存/发通知/加积分） | Published ([阅读原文](https://mp.weixin.qq.com/s/Ebb_dpOxa-rpziOdIg3UyA)) | Ch.4 | `03-behavioral` (`p17_observer`) |
| `#18` | `18-责任链模式.md` | 责任链：提交订单5道关(`OrderHandler`) + 4架构辨析 | Published ([阅读原文](https://mp.weixin.qq.com/s/9PXleMlcV6MzvjXDKROPLg)) | Ch.6 | `03-behavioral` (`p18_chain`) & `04-synthesis-labs` |
| `#19` | `19-命令模式.md` | 命令：批量改价99误填9.9一键撤销(`UpdatePriceCommand`) | Published ([阅读原文](https://mp.weixin.qq.com/s/fW7uPXuf9zSydyvMgy_oag)) | Ch.4 | `03-behavioral` (`p19_command`) |
| `#20` | `20-状态模式.md` | 状态：未支付订单误发货 & `"己支付"` 字符串错别字 | Published ([阅读原文](https://mp.weixin.qq.com/s/uETq1emFHPtufL9nGIE4Ew)) | Ch.4 | `03-behavioral` (`p20_state`) |
| `#21` | `21-策略vs状态.md` | 策略 vs 状态：双胞胎辨析 | Published ([阅读原文](https://mp.weixin.qq.com/s/PU8bxm3Tn2O-azrYWxBz8A)) | 补充（书中无） | `04-synthesis-labs` (`lab01_strategy_vs_state`) |
| `#22` | `22-迭代器模式.md` | 迭代器：数组/List/树形分类三套遍历漏递归少算4000商品 | Published ([阅读原文](https://mp.weixin.qq.com/s/pDb1UujztmDcRBaaITkpGA)) | Ch.11 | `03-behavioral` (`p22_iterator`) |
| `#23` | `23-中介者模式.md` | 中介者：下单页选券带崩积分与提交按钮网状耦合 | Published ([阅读原文](https://mp.weixin.qq.com/s/aJsgBml1tVWXqDHS1yOOIQ)) | Ch.9 | `03-behavioral` (`p23_mediator`) |
| `#24上` | `24-访问者模式-上.md` | 访问者(上)：实物/虚拟/服务商品双重分派加操作 | Published ([阅读原文](https://mp.weixin.qq.com/s/imVY9BmriroqFqj6O0JLhg)) | Ch.3 | `03-behavioral` (`p24_visitor`) |
| `#24下` | `24-访问者模式-下.md` | 访问者(下)：文件系统复盘与“加操作易/加类型难”权衡 | Published ([阅读原文](https://mp.weixin.qq.com/s/gEaImvAzTJqzHHJcp102BQ)) | Ch.3 | `03-behavioral` (`p24_visitor`) |
| `#25` | `25-备忘录模式.md` | 备忘录：大促活动配置 `ActivityConfig` 后悔药快照 | Published ([阅读原文](https://mp.weixin.qq.com/s/UWSQz4VPdii25UYCAptOlg)) | 补充（书中缺失） | `03-behavioral` (`p25_memento`) |
| `#26上` | `26-四个包一层的模式对比-上.md` | 四个“包一层”辨析(识别层)：适配器/装饰器/代理/门面 | Published ([阅读原文](https://mp.weixin.qq.com/s/YWPR1uBLY9amlsC5gTpB7Q)) | 综合升华 | `04-synthesis-labs` (`lab02_four_wrappers`) |
| `#26下` | `26-四个包一层的模式对比-下.md` | 四个“包一层”辨析(实战层)：嵌套组合与抉择 | Published ([阅读原文](https://mp.weixin.qq.com/s/1y_HRRzOvYGpzD97FpO8aw)) | 综合升华 | `04-synthesis-labs` (`lab02_four_wrappers`) |
| `#27上` | `27-同一需求多种解-上.md` | 约束决定模式：同起点场景随约束变化拆出4种架构 | Published ([阅读原文](https://mp.weixin.qq.com/s/onAMIsADu__-pNjwIV65fQ)) | 综合升华 | `04-synthesis-labs` (`lab03_constraint_architectures`) |
| `#27下` | `27-同一需求多种解-下.md` | 决策四步流程与复合需求推演 | Published ([阅读原文](https://mp.weixin.qq.com/s/dqfcKovozsMO53kSlrXW8A)) | 综合升华 | `04-synthesis-labs` (`lab03_constraint_architectures`) |
| `#28上` | `28-隔离变化-上.md` | 23种模式本质：隔离变化（创建型/结构型串讲） | Published ([阅读原文](https://mp.weixin.qq.com/s/7KN_Hs-wBtyihuQmYH36uA)) | 综合升华 | [`CHEATSHEET_23.md`](CHEATSHEET_23.md) & [`README.md`](../README.md) |
| `#28下` | `28-隔离变化-下.md` | 隔离变化（行为型串讲）+ 抽象与组合两招收官 | Published ([阅读原文](https://mp.weixin.qq.com/s/In3hjKZVwF8TmEf5spl6VA)) | 综合升华 | [`CHEATSHEET_23.md`](CHEATSHEET_23.md) & [`README.md`](../README.md) |
| `番外1` | `番外1-解释器模式.md` | 解释器：优惠券规则 DSL AST 与劝退边界 | Draft Created | 补全第23种 | `03-behavioral` (`p29_interpreter`) |
| `番外2` | `番外2-Spring源码里的设计模式.md` | Spring 源码里的设计模式全景映射 | Draft Created | 实战扩展 | 本文档第 3 节 |
| `番外3` | `番外3-过度设计的信号.md` | 过度设计的 8 个信号（30行硬拆150行反例） | Draft Created | 反面收束 | `04-synthesis-labs` (`lab04_overengineering`) |
| `番外4` | `番外4-23种设计模式速查表.md` | 23种设计模式速查表（从麻烦找模式 + 一图流） | Draft Created | 工具速查 | [`CHEATSHEET_23.md`](CHEATSHEET_23.md) & [`一图流长图`](assets/番外4-23种设计模式速查表-一图流.png) |
| `番外5上` | `番外5上-设计模式面试10问-创建与结构.md` | 面试 10 问：创建型 & 结构型 | Draft Created | 面试复盘 | [`INTERVIEW_QA.md`](INTERVIEW_QA.md) |
| `番外5下` | `番外5下-设计模式面试10问-行为与综合.md` | 面试 10 问：行为型 & 综合 | Draft Created | 面试复盘 | [`INTERVIEW_QA.md`](INTERVIEW_QA.md) |
| `番外6` | `番外6-Java8到21的现代设计模式.md` | Java 8–21 现代设计模式演进（Lambda / `sealed` / `record`） | Draft Created | 现代 Java 演进 | `06-modern-java21` |

---

## 3. `番外2`：Spring 源码里的设计模式映射（无 Spring 依赖对照表）

为保持本仓库纯 Java 17 + JUnit 5 的零外部框架依赖，Spring 源码对照以映射索引形式沉淀在此，对应每个模式的独立实现均可直接在实验室模块中运行验证：

| 你天天写的 Spring 机制 | 背后的设计模式 / 原则 | 常见踩坑与原理 | 仓库对应实验包 |
|---|---|---|---|
| `@Autowired` 注入业务接口 | 依赖倒置（DIP）+ 工厂模式（`BeanFactory`） | 高层只依赖接口，容器负责实例装配与替换 | `00-design-principles` (`p02_principles`)、`01-creational` (`p04a`/`p04b`) |
| `@Service` / `@Component` 默认单例 | 单例模式 | 单例 Bean 中严禁存放可变成员状态，否则多线程串数据 | `01-creational` (`p03_singleton`) |
| `@Scope("prototype")` | 作用域语义（**区别于 GoF 原型模式**） | 每次获取创建新 Bean，并非基于 `clone()` 的深浅拷贝 | `01-creational` (`p07_prototype`) |
| `@Transactional` / Spring AOP | 动态代理（JDK `InvocationHandler` / CGLIB） | **内部 `this` 自调用不走代理**，导致事务/切面失效 | `02-structural` (`p10_proxy`) |
| `ApplicationEvent` / `@EventListener` | 观察者模式 | 默认同步广播；一个监听器耗时或异常会拖垮主链路，需配合异步/解耦边界 | `03-behavioral` (`p17_observer`) |
| `JdbcTemplate` / `RestTemplate` | 模板方法 + 门面模式 | 固定连接获取/释放/异常骨架（模板）+ 收口繁琐 JDBC/HTTP API（门面） | `03-behavioral` (`p16_template_method`)、`02-structural` (`p11_facade`) |
| `HandlerInterceptor` 拦截器链 | 责任链模式 | 请求顺序经过多个拦截器，任一节点返回 `false` 立即中断 | `03-behavioral` (`p18_chain`) |
| `Resource`（`ClassPathResource` / `UrlResource`） | 适配器 / 统一抽象 | 将不同来源的资源读取接口统一为一致视图 | `02-structural` (`p08_adapter`) |
| `BeanDefinition` 到 Bean 构建 / `XxxAware` | 建造者 / 好莱坞原则回调 | 复杂组件分步装配，框架在固定生命周期回调业务钩子 | `01-creational` (`p06_builder`)、`03-behavioral` (`p16_template_method`) |
