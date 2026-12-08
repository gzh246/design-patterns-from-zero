# #07 原型模式：大促优惠券浅拷贝共享列表坑

## 1. 线上事故现场

大促活动需要给一批商品批量配置满减券，规则基本一致，只有绑定的 SKU 范围和面额略有差异。为了避免每张券都重新查库和拼装规则，代码直接基于一个配好的“优惠券模板”调用 `clone()` 批量生成几百张券，再改各自的面额与适用商品列表 `applicableSkuIds`。

上线第二天运营发现：**几百张券的适用商品范围全变成了最后那张券绑定的商品**——拿着 A 商品的券能去买 B 商品，直接构成资损漏洞。

## 2. Before 反例与测试锚点

老陈把这叫**“复制了个门牌号”**——Java 默认的 `super.clone()` 是**浅拷贝**：基本类型字段（`discountAmount`）会实打实复制一份，但 `applicableSkuIds` 这种引用字段只复制了指针地址，模板与克隆体指向堆里的同一个 `List`：

![浅拷贝示意图：template 与 newCoupon 的 scope 指向同一个 List](../../../../../../../../../docs/assets/07-浅拷贝示意图.png)

- `before.ShallowCoupon`：实现 `Cloneable` 并直接返回 `super.clone()`。
- 验证测试 `PrototypeTest#before_shallowCloneSharesApplicableSkuIdsListAndCorruptsTemplate`：克隆两张券并修改第 2 张券的 `applicableSkuIds`，结果模板券和第 1 张券的 `applicableSkuIds` 被同步污染。

## 3. After 重构设计

用深拷贝把“房子本身”也一起盖一栋，让每个副本拥有独立的引用字段：
- **拷贝构造函数 / `after.DeepCoupon#deepCopy()`**：显式 `new ArrayList<>(source.applicableSkuIds)` 并复制嵌套的 `after.CouponRule`，性能高且完全绕开 Java `Cloneable` 的设计缺陷；
- **纯 JDK 序列化深拷贝 `after.DeepCoupon#deepCopyViaSerialization()`**：利用字节流序列化再反序列化整棵对象图，当对象嵌套层次很深时不容易遗漏子引用。

## 4. 何时别用 / 避坑红线

- **别跟 Spring 的 `@Scope("prototype")` 混为一谈**：GoF 原型模式关注的是“**怎么造**”（通过克隆已有高成本对象创建副本）；Spring 的 `prototype` 作用域关注的是“**给你几个**”（每次获取创建新 Bean，而不是单例共享）。
- **对象简单且构造不费劲时直接 `new`**：为了复制去实现克隆并维护深浅拷贝语义，反而增加心智负担。
- **如果用了克隆，必须明确深拷贝还是浅拷贝**：凡是包含可变 `List`/`Map`/嵌套对象的模板，务必做深拷贝或使用不可变集合。

## 5. 完整故事与老陈对话入口

想看老陈端着发白老茶杯比喻“门牌号与房子”、吐槽 `Cloneable` 并辨析 Spring `prototype` 的完整故事，请阅读公众号 **「我爱吃薯条111」**：
- [`#07 | 原型模式：你以为复制了，其实只复制了个门牌号`](https://mp.weixin.qq.com/s/1_LExXBY1pJ6tjk4ZvEPyg)

## 推荐 4 步精读顺序

1. **先看“只复制门牌号”的浅拷贝坑**：结合上方浅拷贝示意图读 [`before/ShallowCoupon.java`](before/ShallowCoupon.java)，看清为什么 `super.clone()` 会让模板和克隆体共享同一个 `applicableSkuIds` 列表。
2. **再看两种深拷贝拆雷方案**：读 [`after/CouponRule.java`](after/CouponRule.java) 和 [`after/DeepCoupon.java`](after/DeepCoupon.java)，对比“拷贝构造显式 `new ArrayList` + `new CouponRule`”与“纯 JDK 序列化深拷贝”的取舍。
3. **对照单测看 `assertSame` vs `assertNotSame`**：读 [`PrototypeTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/creational/p07_prototype/PrototypeTest.java)，直观验证基本类型独立而引用列表串号的差异。
4. **亲手单跑一遍测试**：
   ```bash
   mvn -B -pl 01-creational test -Dtest=PrototypeTest
   ```

## 合上代码自检一问

> 业务里常有人用 `BeanUtils.copyProperties(template, target)` 批量复制活动配置对象，如果配置对象里挂着一个 `Map<String, List<Long>> channelSkuMap`，你觉得它和今天 `ShallowCoupon` 的 `super.clone()` 会踩到同一个坑吗？上线前你会怎么拦住它？
