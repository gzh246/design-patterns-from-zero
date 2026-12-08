# 23 种设计模式速查表：从麻烦找模式

> 对应系列 **`#番外4 | 23 种设计模式速查表：从麻烦找模式`** 与 **`#28 | 隔离变化`**。  
> **用法**：不要从左列“模式名”往回套需求；先看最右边 **「你遇到这种情况，就该想到它」**，认出自己手头的麻烦，再往左找它防什么变化、叫什么名字。

---

## 一、创建型（5 种）— 变化发生在「怎么创建对象」

| 模式 | 它在防哪种变化 | 你遇到这种情况，就该想到它 | 仓库实验直达 |
|---|---|---|---|
| **单例** | 实例的数量 | 全局只该有一个（配置中心、连接池），不能造出第二个 | [`p03_singleton`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p03_singleton/README.md) |
| **工厂方法** | 创建哪个类型 | 要 `new` 的类型会不断增加，不想让调用方到处写 `new` / `if-else` | [`p04b_factory_method`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p04b_factory_method/README.md) |
| **抽象工厂** | 创建哪一族 | 一换就得换一整套配套对象（深浅色主题、数据库族），不能混搭 | [`p05_abstract_factory`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p05_abstract_factory/README.md) |
| **建造者** | 复杂的构造过程 | 构造参数又多又杂（同类型参数易传反），还想保证造出来完整、不可变 | [`p06_builder`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p06_builder/README.md) |
| **原型** | 创建的代价 | 对象创建很贵，又要大量造相似的，不如照着现成的深拷贝克隆 | [`p07_prototype`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p07_prototype/README.md) |

---

## 二、结构型（7 种）— 变化发生在「对象怎么组合」

| 模式 | 它在防哪种变化 | 你遇到这种情况，就该想到它 | 仓库实验直达 |
|---|---|---|---|
| **适配器** | 接口不匹配 | 第三方接口和你的对不上，又改不了它，得在中间翻译 | [`p08_adapter`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p08_adapter/README.md) |
| **装饰器** | 功能的自由叠加 | 想给对象加功能、还要能自由组合层层叠加（短信 + 邮件 + 推送） | [`p09_decorator`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p09_decorator/README.md) |
| **代理** | 访问控制 | 访问对象前要加管控（权限、限流、审计、懒加载），但不改它的业务 | [`p10_proxy`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p10_proxy/README.md) |
| **门面** | 子系统的复杂度 | 一堆复杂子系统，想给外面一个简单入口、把乱摊子藏起来 | [`p11_facade`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p11_facade/README.md) |
| **桥接** | 两个维度各自的变化 | 两个维度都在变（支付模式 × 渠道），不想让类乘法爆炸 | [`p12_bridge`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p12_bridge/README.md) |
| **组合** | 层级（树形）结构 | 数据是棵树（文件夹 / 商品分类树），想统一处理「单个」和「一群」 | [`p13_composite`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p13_composite/README.md) |
| **享元** | 对象数量对内存的冲击 | 要造海量相似对象、内存扛不住，想把不变的内部状态共用一份 | [`p14_flyweight`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p14_flyweight/README.md) |

---

## 三、行为型（11 种）— 变化发生在「对象怎么交互、做事」

| 模式 | 它在防哪种变化 | 你遇到这种情况，就该想到它 | 仓库实验直达 |
|---|---|---|---|
| **策略** | 算法（整套做法） | 一件事有多种独立做法、还在不断加，想干掉一长串 `if-else` | [`p15_strategy`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p15_strategy/README.md) |
| **模板方法** | 流程里的某几步 | 几个流程骨架一样、只有某几步不同，不想把骨架抄好几遍 | [`p16_template_method`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p16_template_method/README.md) |
| **观察者** | 谁关心这件事 | 一件事发生，多个互不相干的方要被通知、还会增减 | [`p17_observer`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p17_observer/README.md) |
| **责任链** | 处理环节（可中断） | 请求按顺序过好几道关，任何一道都可能把它拦下 | [`p18_chain`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p18_chain/README.md) |
| **命令** | 请求本身 | 想把「一个操作」存起来、排队、记日志、或者一键撤销 | [`p19_command`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p19_command/README.md) |
| **状态** | 状态相关的行为 | 对象有多种状态、每种行为不同、还会按规则互相流转 | [`p20_state`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p20_state/README.md) |
| **迭代器** | 遍历方式 | 想用统一方式遍历不同结构的集合（数组/List/树），不暴露底层存储 | [`p22_iterator`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p22_iterator/README.md) |
| **中介者** | 对象间的交互关系 | 一堆控件/对象互相调用乱成网，想引个中间人把网理成星形 | [`p23_mediator`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p23_mediator/README.md) |
| **访问者** | 操作的增加 | 对象类型稳定、却要不断加新操作，不想每加一个就改所有类 | [`p24_visitor`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p24_visitor/README.md) |
| **备忘录** | 状态的保存与恢复 | 想给对象状态拍快照存档、之后能回滚到那一刻，又不破坏封装 | [`p25_memento`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p25_memento/README.md) |
| **解释器** | 语法规则 | 要定义一门小语言 / 嵌套规则 DSL，按语法树解析执行 | [`p29_interpreter`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p29_interpreter/README.md) |

---

## 四、8 条最高频「麻烦 → 模式」捷径

| 你眼前的麻烦 | 先想这个模式 |
|---|---|
| 一屏幕 `if-else` 切算法 / 支付方式 | **策略** |
| 要 `new` 的类型越来越多 | **工厂方法**（一族配套则 **抽象工厂**） |
| 接口对不上、改不了第三方 | **适配器** |
| 访问前要加权限 / 日志 / 限流 | **代理**（Spring AOP 就是它） |
| 功能要一层层叠上去、自由组合 | **装饰器** |
| 订单 / 流程状态多、行为随状态变 | **状态** |
| 操作要能撤销、排队、记日志 | **命令** |
| 一件事发生、多方要被通知 | **观察者** |

> 拿不准“包一层”是适配、装饰还是代理？看 [`lab02_four_wrappers`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab02_four_wrappers/README.md)（问意图，别只看类图像不像）。  
> 拿不准同一需求该用哪种架构？看 [`lab03_constraint_architectures`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab03_constraint_architectures/README.md)（先列约束，再选模式）。  
> 怀疑自己是不是写复杂了？先看 [`lab04_overengineering`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab04_overengineering/README.md)（过度设计反例）。

---

## 五、总纲与一图流长图版

> **23 种模式 = 隔离变化；隔离靠的两招 = 抽象（接口）+ 组合（持有对象）。**

![23种设计模式速查表一图流](assets/番外4-23种设计模式速查表-一图流.png)
