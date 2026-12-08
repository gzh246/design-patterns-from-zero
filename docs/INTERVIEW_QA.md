# 设计模式面试 20 问精选（创建 · 结构 · 行为 · 综合）

> 整理自系列 **`#番外5（上）`** 与 **`#番外5（下）`**。  
> 面试官问设计模式，最怕死背定义不会举反例、分不清长得像的模式。每题包含：**考官怎么问 → 30 秒答法 → 高频踩坑 → 仓库可运行实验锚点**。

---

## 第一部分：创建型 & 结构型 10 问

### Q1. 单例模式有几种写法？双重检查锁为什么要加 `volatile`？
- **考官怎么问**：手写单例；懒汉式线程安全怎么实现；DCL 为什么要 `volatile`？
- **30 秒答法**：常见写法有饿汉、懒汉、DCL + `volatile`、静态内部类、枚举。DCL 两道 `if` 之间加 `synchronized`，且实例引用必须加 `volatile`——防止指令重排把“分配了内存但尚未初始化完成的对象”暴露给另一个线程。生产环境最省心的是**枚举单例**（天然防反射和序列化后门）。
- **高频踩坑**：以为加了 `synchronized` 就不用 `volatile`，高并发下仍可能拿到半初始化对象。
- **实验直达**：[`01-creational/p03_singleton`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p03_singleton/README.md)

### Q2. 饿汉和懒汉怎么选？什么时候别用单例？
- **考官怎么问**：饿汉懒汉区别？单例有什么缺点？
- **30 秒答法**：饿汉在类加载时创建、天生线程安全但不用也占内存；懒汉按需创建但要解决并发安全。没有明确的“全局唯一资源”需求（如连接池、配置）就别用单例，否则会变成隐式全局状态，极难单元测试。
- **高频踩坑**：把普通 Service、工具类或带状态对象全部做成单例，导致多线程串数据。
- **实验直达**：[`01-creational/p03_singleton`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p03_singleton/README.md) / [`04-synthesis-labs/lab04_overengineering`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab04_overengineering/README.md)

### Q3. 简单工厂、工厂方法、抽象工厂有什么区别？
- **考官怎么问**：三个工厂怎么分？什么时候上抽象工厂？
- **30 秒答法**：**简单工厂**用一个工厂类按参数 `new` 不同产品，新增产品需改工厂（违反开闭）；**工厂方法**每种产品对应一个工厂，新增产品只加新类；**抽象工厂**用于创建**一族配套**对象（如深色/浅色皮肤的按钮+弹窗），防止跨族混搭。
- **高频踩坑**：只有两三个几乎不变的类型，硬上工厂方法+抽象工厂，类数量暴涨。
- **实验直达**：[`p04a_simple_factory`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p04a_simple_factory/README.md) · [`p04b_factory_method`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p04b_factory_method/README.md) · [`p05_abstract_factory`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p05_abstract_factory/README.md)

### Q4. 建造者模式和一堆参数的构造函数有什么区别？
- **考官怎么问**：什么时候用 Builder？和 setter 相比优势在哪？
- **30 秒答法**：参数多、有必填有可选、希望构造完成就**不可变**时用 Builder。相比多参构造，链式命名不会把相邻同类型字段（如 `stock` 与 `productId`）传反；相比 setter，在 `build()` 阶段统一校验，不会出现半成品对象。
- **高频踩坑**：只有三四个字段也硬套 Builder，平白增加样板代码；Java 16+ 简单数据载体优先考虑 `record`。
- **实验直达**：[`01-creational/p06_builder`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p06_builder/README.md) · [`06-modern-java21/modern_record_builder`](../06-modern-java21/src/main/java/com/designpatterns/fromzero/modern21/modern_record_builder/README.md)

### Q5. 深拷贝和浅拷贝有什么区别？原型模式解决什么问题？
- **考官怎么问**：`Object.clone()` 是深还是浅？怎么实现深拷贝？
- **30 秒答法**：默认 `clone()` 是**浅拷贝**：只复制对象本身与基本类型，内部引用字段（如 `List<String>`）仍指向同一份内存，改克隆体会污染原对象。深拷贝需要把引用字段也递归拷贝（拷贝构造 / 显式复制集合 / 序列化）。当创建代价高且需要大量相似对象时用原型模式。
- **高频踩坑**：以为重写了 `clone()` 返回 `super.clone()` 就万事大吉，结果列表被共享篡改。
- **实验直达**：[`01-creational/p07_prototype`](../01-creational/src/main/java/com/designpatterns/fromzero/creational/p07_prototype/README.md)

### Q6. 适配器、装饰器、代理、门面——四个「包一层」怎么分？
- **考官怎么问**：类图都很像，核心差异在哪？
- **30 秒答法**（背意图，别背类图）：**适配器**是接口不匹配做翻译；**装饰器**保持同接口，层层叠加增强功能；**代理**保持同接口，重点在访问控制（权限/审计/懒加载）；**门面**是把复杂子系统收口成一个简单入口，不是一对一包装。
- **高频踩坑**：只看 UML 都是“包了一个对象”，把增强和管控混淆，或给简单 CRUD 套空代理。
- **实验直达**：[`04-synthesis-labs/lab02_four_wrappers`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab02_four_wrappers/README.md)

### Q7. 静态代理和动态代理区别？JDK 动态代理和 CGLIB 呢？
- **考官怎么问**：Spring AOP 底层是什么？为什么有时代理不生效？
- **30 秒答法**：静态代理为每个目标手写代理类，容易类爆炸；动态代理在运行时动态生成，一份切面逻辑套用多个目标。JDK 动态代理基于接口（`InvocationHandler`），目标必须有接口；CGLIB 通过继承子类实现，`final` 类/方法无法代理。内部 `this` 自调用不经过代理对象是 AOP 失效常见原因。
- **高频踩坑**：目标方法没有接口（用 JDK 代理）或加了 `final`（用 CGLIB），或类内部调用导致事务/日志切面漏掉。
- **实验直达**：[`02-structural/p10_proxy`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p10_proxy/README.md)

### Q8. 桥接模式解决什么问题？和策略像吗？
- **考官怎么问**：桥接和策略区别？什么场景用桥接？
- **30 秒答法**：**桥接**用来拆分**两个独立变化的维度**（例如支付模式 × 支付渠道），把 M×N 继承爆炸拆成 M+N 组合；策略侧重**单一维度算法可替换**。
- **高频踩坑**：明明只有一个维度在变，硬拆“抽象+实现”两层，徒增跳转复杂度。
- **实验直达**：[`02-structural/p12_bridge`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p12_bridge/README.md)

### Q9. 组合模式是什么？和树形数据结构什么关系？
- **考官怎么问**：组合模式适用场景？`Leaf` 和 `Composite` 区别？
- **30 秒答法**：用树形结构表示“部分-整体”关系，让客户端**统一对待单个对象与组合对象**（共享同一接口，如 `CatalogNode` 统管 `Product` 与 `Category`）。`Leaf` 无子节点，`Composite` 持有子节点集合并递归委托。
- **高频踩坑**：只有两层扁平列表就硬套组合模式，不如直接操作 `List`。
- **实验直达**：[`02-structural/p13_composite`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p13_composite/README.md)

### Q10. 享元模式是什么？和对象池一样吗？
- **考官怎么问**：享元怎么省内存？什么是内部状态与外部状态？
- **30 秒答法**：享元把状态拆成**可共享的不可变内部状态**（如地图图标样式）和**由调用方传入的外部状态**（如经纬度），相同内部状态在工厂中只存一份。对象池管理“借出-归还”的完整可变资源（如连接池），而享元是只读内部状态的复用。
- **高频踩坑**：把会变的外部状态放进享元实例里，导致一个点改坐标全图乱套。
- **实验直达**：[`02-structural/p14_flyweight`](../02-structural/src/main/java/com/designpatterns/fromzero/structural/p14_flyweight/README.md)

---

## 第二部分：行为型 & 综合 10 问

### Q11. 策略模式和状态模式有什么区别？（高频）
- **考官怎么问**：类图几乎一样，怎么区分？
- **30 秒答法**：**策略听外面的**——由调用方外部挑选可替换算法，策略彼此互不知道；**状态自己管下家**——状态内部包含流转规则，执行动作后会把上下文切到下一个状态（`Unpaid -> Paid -> Shipped`）。
- **高频踩坑**：用策略模式硬写状态机，导致状态流转条件散落外部，比 `if-else` 更难维护。
- **实验直达**：[`04-synthesis-labs/lab01_strategy_vs_state`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab01_strategy_vs_state/README.md) · [`p15_strategy`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p15_strategy/README.md) · [`p20_state`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p20_state/README.md)

### Q12. 观察者模式和发布-订阅一样吗？
- **考官怎么问**：观察者怎么实现？和消息队列（MQ）什么关系？
- **30 秒答法**：观察者中主题（Subject）直接维护观察者列表并触发回调，通常在同一进程内；发布-订阅在中间多了一层事件总线 / Broker，发布方和订阅方完全不知道彼此存在，更容易跨进程扩展。
- **高频踩坑**：同步观察者里执行重耗时任务，一个观察者卡死或抛异常拖垮整个主链路。
- **实验直达**：[`03-behavioral/p17_observer`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p17_observer/README.md)

### Q13. 责任链、管道、事务——支付后四个任务怎么选？
- **考官怎么问**：责任链适用场景？和装饰器链有什么区别？
- **30 秒答法**：同一段“支付后任务（扣库存/发通知/加积分/记日志）”，**约束决定架构**：彼此独立 → **观察者**；一步失败后面全停 → **责任链**；每步必跑且传递加工结果 → **管道（Pipeline）**；要么全成要么全回滚 → **Saga / 事务**。责任链可随时中断请求，装饰器则是层层叠加通常不拦截。
- **高频踩坑**：不需要短路的场景强行用责任链，或者把需要事务回滚的链路做成普通异步广播。
- **实验直达**：[`04-synthesis-labs/lab03_constraint_architectures`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab03_constraint_architectures/README.md) · [`p18_chain`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p18_chain/README.md)

### Q14. 命令模式有什么用？和策略差在哪？
- **考官怎么问**：为什么要把一个方法调用封装成 Command 对象？
- **30 秒答法**：策略解决“多种做法选一种”；命令把“一次操作本身”变成可存储对象，从而支持**撤销（undo）/ 重做、排队、审计日志、宏命令批处理**（如运营手抖将商品 99 改成 9.9 后一键回滚）。
- **高频踩坑**：不需要撤销/排队/日志的普通 CRUD 硬包一层 Command + Invoker。
- **实验直达**：[`03-behavioral/p19_command`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p19_command/README.md)

### Q15. 模板方法和策略有什么区别？
- **考官怎么问**：两者都在替换部分逻辑，怎么选？
- **30 秒答法**：**模板方法靠继承**，父类 `final` 方法锁定主流程骨架，子类重写其中差异步骤；**策略靠组合**，把整套算法抽成接口注入，支持运行时替换。流程骨架固定只换几步用模板；整套算法需要自由切换用策略。Java 8+ 中简单步骤差异也可用 `Consumer`/`Function` 回调替代子类继承。
- **高频踩坑**：只有一两行校验不同就建出庞大策略族+工厂。
- **实验直达**：[`p16_template_method`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p16_template_method/README.md) · [`06-modern-java21/modern_strategy_template`](../06-modern-java21/src/main/java/com/designpatterns/fromzero/modern21/modern_strategy_template/README.md)

### Q16. 迭代器模式了解吗？`for-each` 和 `ConcurrentModificationException`？
- **考官怎么问**：增强 `for` 底层是什么？为什么遍历时直接 `list.remove()` 会报错？
- **30 秒答法**：`for-each` 编译后就是调用 `Iterable.iterator()` 的 `hasNext()` + `next()`；普通集合迭代时会校验 `modCount`，遍历中直接调用集合自身的增删方法会触发 fail-fast 抛出 `ConcurrentModificationException`，应使用 `iterator.remove()`。自定义迭代器可统一数组、`List`、树形分类等多种存储结构的遍历口径。
- **高频踩坑**：修改集合底层存储结构（如数组改 List 或加树节点）时复制粘贴循环漏掉递归逻辑，导致统计口径缺漏。
- **实验直达**：[`03-behavioral/p22_iterator`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p22_iterator/README.md)

### Q17. 中介者模式和观察者有什么区别？
- **考官怎么问**：中介者解决什么问题？会不会把中介者写成一个大上帝类？
- **30 秒答法**：观察者是“一对多事件广播”，订阅者彼此无关；中介者是把“多对象 N×N 网状联动”（例如下单页优惠券、积分、提交按钮互相牵扯）收拢成星形交互，协作规则集中在中介者里。需要控制中介者边界，避免变成什么都塞进去的上帝类。
- **高频踩坑**：只有两个对象互相调用也硬上中介者。
- **实验直达**：[`03-behavioral/p23_mediator`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p23_mediator/README.md)

### Q18. 访问者模式了解吗？什么叫双重分派？Java 21 怎么看它？
- **考官怎么问**：访问者优缺点？什么是双重分派？
- **30 秒答法**：通过 `element.accept(visitor)` 再回调 `visitor.visit(this)` 完成根据“元素类型 + 访问者类型”的两次动态分派。优点是**加操作容易**，代价是**加元素类型极其痛苦**（所有访问者都要改）。在 Java 21 中，如果数据结构稳定，可用 **`sealed interface` + `record` + 无 `default` 的 `switch` 模式匹配**由编译器检查穷举，大幅简化访问者样板代码。
- **高频踩坑**：元素类型还在频繁新增时强上访问者模式。
- **实验直达**：[`03-behavioral/p24_visitor`](../03-behavioral/src/main/java/com/designpatterns/fromzero/behavioral/p24_visitor/README.md) · [`06-modern-java21/modern_visitor_sealed`](../06-modern-java21/src/main/java/com/designpatterns/fromzero/modern21/modern_visitor_sealed/README.md)

### Q19. 七大设计原则里面试最爱考哪几条？
- **考官怎么问**：说说你理解的设计原则，并在项目里举出反例。
- **30 秒答法**：重点讲清四条并配反例——**单一职责**（变化原因唯一，别把用户、邮件、导出塞进同一个 `UserService`）、**开闭**（扩展新券种/支付方式靠加类而非改核心 `if-else`）、**依赖倒置**（高层依赖 `OrderDao` 抽象而非死绑 `MySQLOrderDao`）、**里氏替换**（子类不能破坏父类契约，如膨胀券继承折扣券返回 `-20` 导致倒贴余额）；再用**接口隔离**、**迪米特**、**合成复用**收尾。
- **高频踩坑**：只背定义不说反例；或者误以为“所有代码都要做到开闭”。
- **实验直达**：[`00-design-principles/p02_principles`](../00-design-principles/src/main/java/com/designpatterns/fromzero/principles/p02_principles/README.md)

### Q20. 什么时候不应该用设计模式？如何防止过度设计？
- **考官怎么问**：设计模式有什么缺点？你怎么避免过度设计？
- **30 秒答法**：只有当变化**真实存在、反复发生、已经带来修改痛苦**时才引入模式。如果一个配置只有两种格式且确定不会扩展，把 30 行代码拆成 150 行“工厂 + 策略”只会增加阅读跳转与维护成本。遵循 YAGNI，先写清晰直白的代码，等变化真的来敲门再重构。
- **高频踩坑**：面试一味炫模式名字，却忽略模式带来的间接层成本与团队可读性代价。
- **实验直达**：[`04-synthesis-labs/lab04_overengineering`](../04-synthesis-labs/src/main/java/com/designpatterns/fromzero/labs/lab04_overengineering/README.md)
