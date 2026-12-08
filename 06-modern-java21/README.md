# 06-modern-java21：Java 8–21 现代设计模式演进实验室

> 对应公众号 **`番外6 | Java 8 到 21：哪些设计模式被新语法"干掉"了？`**

**新语法不是来消灭设计模式的，而是消灭当年因为语言不够顺手而被迫写出来的样板代码。**  
“隔离变化”的思想一行没少，只是脚手架变轻了。

## 实验包清单（JDK 21）

| 实验包 | 经典模式 | Java 8–21 现代演进 | 仍需退回经典类的边界 |
|---|---|---|---|
| [`modern_strategy_template`](src/main/java/com/designpatterns/fromzero/modern21/modern_strategy_template/README.md) | 策略 & 模板方法 | `BiFunction` + `Map` 替代小策略类；`Consumer` 组合替代模板继承 | 超过 15 行复杂逻辑或需依赖注入时，切忌塞进 Lambda（防止线上 `lambda$process$3` 堆栈黑盒） |
| [`modern_visitor_sealed`](src/main/java/com/designpatterns/fromzero/modern21/modern_visitor_sealed/README.md) | 访问者模式（双重分派） | `sealed interface` + `record` + Java 21 穷尽 `switch` 模式匹配（**无 `default`**） | 类型不稳定时依然难改（结构权衡不变）；老 JDK 8/11 环境仍需双重分派 |
| [`modern_record_builder`](src/main/java/com/designpatterns/fromzero/modern21/modern_record_builder/README.md) | 建造者模式（轻量值对象） | `record` + 紧凑构造器校验 | 字段极多且大量可选参数（如 16 参 `Order`）时 Builder 依然不可替代 |

## 运行本模块测试（需要 JDK 21）

```bash
# 从根目录自动激活 java21 profile（或显式 -Pjava21）
mvn -B -Pjava21 test

# 或直接单测本模块
mvn -B -f 06-modern-java21/pom.xml test
```
