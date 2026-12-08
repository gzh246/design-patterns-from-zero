# #10（上/下）| 代理模式：静态代理看门人与 JDK 动态代理

## 1. 线上事故 / 痛点现场

后台管理系统里，“删除订单”“锁定用户”属于高危敏感操作，必须先校验管理员权限并写审计日志。
- **直接写在业务方法里**：几十个方法都复制粘贴 `if (!isAdmin)` + `auditLog(...)`，业务代码又脏又重复；
- **裸奔上线（Before）**：如果业务类 `OrderServiceImpl` 没加这层保护，普通客服或未登录请求也能直接删订单，且事后查不到一条审计日志；
- **只写静态代理**：虽然把鉴权和日志挪出了 `OrderServiceImpl`，但有多少个 Service（`OrderService`、`UserService`、`ProductService`……）就得手写多少个几乎一模一样的 `XxxServiceProxy`。

## 2. Before 反例与测试锚点

- `before.OrderServiceImpl`：没有任何权限校验与审计日志，普通用户可直接删单且不留痕。
- 测试锚点：`ProxyPatternTest#before_unprotectedOrderServiceAllowsUnauthorizedDeleteWithoutAudit` 复现未加代理门卫时的越权删单漏洞。

## 3. After 重构设计 & Mermaid 流程图

本实验同时给出 **#10(上) 静态代理** 与 **#10(下) JDK 动态代理**：
1. **静态代理 `after.OrderServiceProxy`**：实现 `OrderService` 并持有 `OrderServiceImpl`，拦截 `deleteOrder` 做鉴权与审计。
2. **JDK 动态代理 `after.AuthLogHandler`**：实现 `InvocationHandler`，通过 `Proxy.newProxyInstance` 在运行时自动生成代理对象，一份门卫逻辑同时套在 `OrderService` 和 `UserService` 上。

```mermaid
sequenceDiagram
    participant Caller as 调用方
    participant Proxy as 代理门卫 (OrderServiceProxy / AuthLogHandler)
    participant Auth as AuthContext & AuditLogger
    participant Real as 真身 (OrderServiceImpl / UserServiceImpl)

    Caller->>Proxy: deleteOrder("ORD-1001")
    Proxy->>Auth: 校验 UserPrincipal.admin()
    alt 非管理员或未登录
        Auth-->>Proxy: DENIED + 记录拒绝审计日志
        Proxy-->>Caller: 抛出 NoPermissionException (不碰真身)
    else 管理员放行
        Auth-->>Proxy: ALLOWED + 记录操作审计日志
        Proxy->>Real: 转发 deleteOrder("ORD-1001")
        Real-->>Caller: 完成业务执行
    end
```

## 4. 何时别用 / 避坑红线

- **JDK 动态代理 vs CGLIB**：JDK 原生动态代理要求目标类**必须实现接口**（如 `OrderService`）；无接口类则需 CGLIB 生成子类（但代理不了 `final` 类或 `final` 方法）。
- **经典大坑：内部 `this` 自调用不走代理**：代理包在对象外面，类内部 `this.otherMethod()` 会绕过代理，这也是 Spring `@Transactional` 自调用失效的根因。
- **与装饰器的区别**：装饰器为了**增强功能**（常叠多层）；代理为了**控制访问**（通常一层，把门设卡）。

## 5. 完整故事与老陈对话入口

想看静态代理到动态代理的推演、CGLIB 对比以及 Spring AOP 底层内幕，请阅读公众号 **「我爱吃薯条111」** 系列文章：  
→ **[`#10（上）| 代理模式：在你碰到真身之前，先拦一道`](https://mp.weixin.qq.com/s/sawfdBcevoSFz4OEaKTaeQ)** & **[`#10（下）| 动态代理：一份门卫逻辑，套遍所有对象`](https://mp.weixin.qq.com/s/CBKAnF_bW__194ikG6LlIg)**（见 [全系列篇目索引](../../../../../../../../../docs/ARTICLE_MAPPING.md)）

## 推荐 4 步精读顺序

1. **看裸奔业务反例**：打开 [`before/OrderServiceImpl.java`](before/OrderServiceImpl.java)，看清不设门卫时删单操作如何毫无鉴权与审计痕迹。
2. **看静态代理职责分离与痛点**：对照 [`after/OrderServiceImpl.java`](after/OrderServiceImpl.java) 与 [`after/OrderServiceProxy.java`](after/OrderServiceProxy.java)，感受把鉴权/审计抽离出业务类后的清爽，同时体会“每个 Service 手写一个代理类”的样板痛点。
3. **精读 JDK 动态代理核心**：打开 [`after/AuthLogHandler.java`](after/AuthLogHandler.java)（配合 [`after/UserServiceImpl.java`](after/UserServiceImpl.java)），逐行吃透 `Proxy.newProxyInstance` 的 3 个参数、`Object.class` 放行原因，以及 `InvocationTargetException` 拆包还原真实异常的关键写法。
4. **跑对比测试验证**：阅读 [`ProxyPatternTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/structural/p10_proxy/ProxyPatternTest.java) 并执行单跑命令验证静态代理与动态代理效果：
   ```bash
   mvn -B -pl 02-structural test -Dtest=ProxyPatternTest
   ```

## 合上代码自检一问

> 在 `AuthLogHandler#invoke` 里，如果删掉 `catch (InvocationTargetException ex) { throw ex.getTargetException(); }` 或者忘了放行 `Object.class` 方法，线上调用方具体会踩到什么坑？另外，代理和装饰器代码长得那么像，你用哪一句话把它们彻底分开？
