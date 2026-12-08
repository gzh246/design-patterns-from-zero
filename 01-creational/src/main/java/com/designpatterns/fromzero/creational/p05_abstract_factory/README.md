# #05 抽象工厂：深色/浅色主题组件成套防混搭

## 1. 线上事故现场

后台系统上线深色模式时，给按钮、输入框、弹窗各自配了独立的工厂，每个工厂都接收一个 `theme` 字符串。自测没发现异常，提测后测试同学直接截了张图：**深色按钮和深色弹窗里，嵌着一个亮白色的输入框（或是深色按钮配亮色弹窗）**，刺眼得像黑夜里打手电。

翻代码发现，复制粘贴时其中一个工厂参数手滑传成了 `"light"`——三个独立工厂谁也不知道隔壁传了什么主题，语法完全合法，线上照样混搭。

## 2. Before 反例与测试锚点

- `before.ButtonFactory` / `InputFactory` / `DialogFactory` + `before.IndependentFactoryPage`：分别传三次 `theme` 参数构造页面组件，允许 `DarkButton` 与 `LightDialog` / `LightInput` 混搭成立。
- 验证测试 `AbstractFactoryTest#before_independentFactoriesAllowDarkButtonWithLightDialogMismatch`：传入 `"dark"` 与 `"light"` 制造出 `DarkButton + LightDialog` 的混搭页面并被 `isCohesiveTheme() == false` 捕获。

## 3. After 重构设计

把“单个产品工厂”升级为“**整族成套交付**”的抽象工厂：

| 产品族（行） \ 产品等级（列） | `Button` | `Input` | `Dialog` |
|---|---|---|---|
| **深色主题（`DarkThemeFactory`）** | `DarkButton` | `DarkInput` | `DarkDialog` |
| **亮色主题（`LightThemeFactory`）** | `LightButton` | `LightInput` | `LightDialog` |

- `after.ThemeFactory`：定义一套主题必须配齐的三个组件创建方法。
- `after.DarkThemeFactory` / `LightThemeFactory`：分别锁定“深色这一整行”和“亮色这一整行”，主题不再由调用方传三次字符串决定。
- `after.ThemePageRenderer#renderPage(ThemeFactory)`：整页只依赖一个 `ThemeFactory` 实例，从结构上彻底杜绝组件串味；新增主题（如“护眼绿”`GreenThemeFactory`）只需新增一行实现，老代码零修改。

## 4. 何时别用 / 避坑红线

- **加行（产品族）容易，加列（产品等级）要命**：如果要给所有主题新增第四种组件 `Switch`，必须修改 `ThemeFactory` 接口并改动每一个具体工厂，严重违反开闭原则。
- **适用边界**：只用在“**产品族经常增加，但族内组件种类相对稳定**”且“**组件必须成套匹配、不能混搭**”的场景（如跨端 UI 皮肤、多数据库方言套件）。

## 5. 完整故事与老陈对话入口

想看“三个互不认识的师傅”与二维表（产品族 vs 产品等级）的完整双人对话，请阅读公众号 **「我爱吃薯条111」**：
- [`#05 | 抽象工厂：当对象必须"成套"出现`](https://mp.weixin.qq.com/s/bDh5acNiH-CUPFPEgySpJg)

## 推荐 4 步精读顺序

1. **先看三个独立工厂怎么混搭串味**：读 [`before/IndependentFactoryPage.java`](before/IndependentFactoryPage.java)，注意它为什么被迫传三次 `theme` 字符串且编译期拦不住手滑。
2. **再看抽象工厂怎么锁死“一整套产品族”**：读 [`after/ThemeFactory.java`](after/ThemeFactory.java)、[`after/DarkThemeFactory.java`](after/DarkThemeFactory.java) 和 [`after/ThemePageRenderer.java`](after/ThemePageRenderer.java)，对照上面的二维表记住“加行容易、加列要命”。
3. **对照单测看成套防混搭与新增主题**：读 [`AbstractFactoryTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/creational/p05_abstract_factory/AbstractFactoryTest.java)，体会 `greenThemeFactory` 横向加一行时的零改动优势。
4. **亲手单跑一遍测试**：
   ```bash
   mvn -B -pl 01-creational test -Dtest=AbstractFactoryTest
   ```

## 合上代码自检一问

> 你们的数据中台同时支持 MySQL、PostgreSQL 和 Oracle 三套数据库方言，每套都有“连接、SQL 生成器、事务管理器”三个必须配套的组件；但如果产品经理说每个月都要往组件套件里新增一个新组件类型（列不停在变），你还敢直接套抽象工厂吗？为什么？
