# #03（上/下）单例模式：半夜连接池被打挂与反射/序列化后门

## 1. 线上事故现场

凌晨两点值班运维报警：**数据库连接数在几分钟内从几十飙到满载，线上全在超时 `too many connections`**。排查发现并非死循环建连，而是本该“全局唯一、最多开 50 条连接”的懒汉式 `ConnectionPool`，在高并发流量下被造出了多个实例，每个实例一上来就新开 50 条连接，直接把数据库打穿。

随后在面试与 Spring 实战复盘中，又踩到另外三颗雷：
- **加锁止血太慢**：直接给 `getInstance()` 加 `synchronized`，每次获取连接池都要排队抢锁；
- **反射 & 序列化后门**：普通的 `private` 构造能被 `setAccessible(true)` 撬开，实现 `Serializable` 后反序列化也会偷偷造出第二个实例；
- **单例存状态串数据**：Spring Bean 默认单例，一旦在服务类里挂 `private int currentUserId` 成员变量，多线程下 A 用户的订单会算到 B 用户头上。

## 2. Before 反例与测试锚点

- `before.NaiveConnectionPool`：经典 `if (instance == null) { instance = new ... }` 懒汉式写法，暴露测试可控钩子 `setBeforeCreateHook(Runnable)`，在测试中用 `CyclicBarrier(2)` 精确卡住两个线程同时穿过 `null` 判断窗口，零概率失败地复现：
  - 产出 `> 1` 个不同实例（`2` 个）；
  - 累计打开 `> 50` 条连接（`100` 条）。
- `before.StatefulOrderService`：在单例中存放可变字段 `currentUserId`，复现并发下用户身份串号。
- 对照测试：`SingletonTest#before_naiveLazyPoolBreaksUnderConcurrencyAndExceeds50Connections`、`before_statefulSingletonCorruptsUserAcrossThreads`。

## 3. After 重构设计

1. **`after.DclConnectionPool`（双重检查锁 `DCL + volatile`）**：`volatile` 禁止 `new` 的指令重排（防止其他线程拿到“引用已赋值但连接还没初始化完”的半成品），外层 `if` 实现创建后无锁读取，构造函数与 `readResolve()` 防御反射与反序列化。
2. **`after.HolderConnectionPool`（静态内部类，手写懒加载首选）**：把“懒加载 + 线程安全”外包给 JVM 类加载机制——首次访问 `Holder.INSTANCE` 时才加载并由 JVM 加锁初始化，之后零锁读取，同时加构造防反射与 `readResolve()`。
3. **`after.EnumConnectionPool`（单元素枚举，最彻底的防线）**：JVM 规范原生保证类加载唯一实例、禁止反射创建枚举对象、反序列化直接返回原枚举常量，一招焊死所有后门。
4. **`after.StatelessOrderService`（无状态服务）**：将 `userId` 等请求级数据留在方法参数与局部变量中，不挂到单例成员变量上。

## 4. 何时别用 / 避坑红线

- **别把单例当成“方便的全局变量”**：到处在业务方法里硬编码 `Xxx.getInstance()` 会隐藏依赖、破坏可测性（无法替身/Mock）；业务服务优先交给依赖注入容器管理，并保持**无状态**。
- **手写 DCL 漏掉 `volatile` 等于埋雷**：JDK 17 下同样存在指令重排风险，不能省略 `volatile`。
- **重资源对象优先懒加载（`Holder` / `Enum` 按需权衡）**：必然用到且轻量的配置用饿汉/枚举；确定可能用不上的重连接池用 `Holder` 懒加载。

## 5. 完整故事与老陈对话入口

想看凌晨两点救火、老陈画并发时间线拆解指令重排，以及面试官用反射撬开单例的完整双人对话，请阅读公众号 **「我爱吃薯条111」**：
- [`#03（上）| 单例模式：一个半夜把数据库打挂的故事`](https://mp.weixin.qq.com/s/0tdN-lUf1HgiphClEl-CNQ)
- [`#03（下）| 单例模式：那几个偷偷造出第二个实例的"后门"`](https://mp.weixin.qq.com/s/BuYiizDAIqqP0YgVlTiLnQ)

## 推荐 4 步精读顺序

1. **先看两起反例事故怎么炸**：读 [`before/NaiveConnectionPool.java`](before/NaiveConnectionPool.java)（盯紧 `if (instance == null)` 并发门缝）和 [`before/StatefulOrderService.java`](before/StatefulOrderService.java)（看 Spring 单例存成员变量怎么串用户）。
2. **由浅入深看三种正确单例写法**：
   - 先读 [`after/DclConnectionPool.java`](after/DclConnectionPool.java)（按文件里的【第一遍先看】与【第二遍进阶看】分两轮读，别一口气被反射/序列化吓住）；
   - 再读 [`after/HolderConnectionPool.java`](after/HolderConnectionPool.java)（手写懒加载最清爽方案）和 [`after/EnumConnectionPool.java`](after/EnumConnectionPool.java)（生产最省心的防后门终极写法）；
   - 顺手对照 [`after/StatelessOrderService.java`](after/StatelessOrderService.java)，把“单例必须无状态”刻进肌肉记忆。
3. **打开并发测试看怎么“抓现行”**：读 [`SingletonTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/creational/p03_singleton/SingletonTest.java)，放心跳过 `CyclicBarrier` 等测试脚手架的恐惧——注释里已标明它们只是用来稳定复现并发场景。
4. **亲手单跑一遍测试**：
   ```bash
   mvn -B -pl 01-creational test -Dtest=SingletonTest
   ```

## 合上代码自检一问

> 团队里有人在 Spring `@Service` 里随手加了个 `private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");` 或 `private Long currentTenantId;`，说“反正代码少写两行参数挺省事”——你会用今天看到的哪两段代码反例劝住他，并且给出什么改法？
