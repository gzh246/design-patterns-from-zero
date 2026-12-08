# #16 模板方法模式：骨架我定，细节你填

## 1. 线上事故 / 痛点现场

支付宝、微信、花呗三个支付服务各自抄了一整套流程：`校验参数 -> 创建支付单 -> 调渠道支付 -> 处理回调 -> 更新状态`。后来产品要求在“创建支付单”和“调支付”之间加一道“风控检查”——改了支付宝、改了微信，结果**漏改了花呗**，导致花呗支付直接绕过风控扣款，酿成线上安全漏洞。

## 2. Before 反例与测试锚点

- `before.DuplicatedAlipayService`、`before.DuplicatedWechatService`、`before.DuplicatedHuabeiService`：各自复制一份支付流程，且花呗漏加 `RISK_CHECK`。
- 测试锚点 `TemplateMethodPayTest#before_duplicatedSkeletonCausesHuabeiToBypassRiskCheck`：验证支付宝与微信执行了 `RISK_CHECK`，而 `DuplicatedHuabeiService` 静默跳过了风控步骤。

## 3. After 重构设计

- **父类锁死骨架**：`after.AbstractPayService#pay` 使用 `final` 修饰，强制执行唯一顺序 `VALIDATE -> CREATE_PAY_ORDER -> RISK_CHECK -> doPay -> HANDLE_CALLBACK -> UPDATE_STATUS_PAID -> afterPayHook`。
- **公共步骤收口**：校验、建单、风控、回调、更新状态只在父类写一次，全渠道自动同步生效。
- **子类只填空**：`AlipayService`、`WechatService`、`HuabeiService` 仅实现 `doPay(...)`；可选步骤通过钩子方法 `afterPayHook(...)` 扩展（见 `TemplateMethodPayTest#after_abstractPayServiceEnforcesUnifiedSkeletonAndHook`）。

## 4. 何时别用 / 避坑红线

- **骨架本身经常变动时别用**：模板方法假设主流程顺序稳定；如果连步骤顺序都频繁变化，父类会被改得很难受。
- **需要运行时动态切换整套算法时用策略**：模板方法靠继承（编译期绑定），策略靠组合（运行时可换）。

## 5. 完整故事与原文入口

想看完整老陈对比“策略 vs 模板方法”的对话与 `HttpServlet` / `JdbcTemplate` 源码映射，请读公众号 **「我爱吃薯条111」** 原文：  
→ **[`#16 | 模板方法：骨架我定，细节你填`](https://mp.weixin.qq.com/s/3bkl7Cr0W2mWMidhVbaxew)**

## 推荐 4 步精读顺序

1. **先看事故现场，找到复制粘贴的漏洞**：对照 [`before/DuplicatedAlipayService.java`](before/DuplicatedAlipayService.java) 和 [`before/DuplicatedHuabeiService.java`](before/DuplicatedHuabeiService.java)，一眼找出花呗为何漏掉 `RISK_CHECK`。
2. **再看父类如何用 `final` 锁死主流程**：精读 [`after/AbstractPayService.java`](after/AbstractPayService.java)，重点看 `final pay()`、抽象方法 `doPay()` 与默认空实现钩子 `afterPayHook()` 的三层分工。
3. **对照普通子类与带钩子的子类**：依次看 [`after/AlipayService.java`](after/AlipayService.java) 和 [`after/HuabeiService.java`](after/HuabeiService.java)，感受子类只需填差异项、按需覆写钩子。
4. **跑通单测确认所有渠道共享风控防线**：读 [`TemplateMethodPayTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/behavioral/p16_template_method/TemplateMethodPayTest.java)，并执行单跑命令：
   ```bash
   mvn -B -pl 03-behavioral test -Dtest=TemplateMethodPayTest
   ```

## 合上代码自检一问

如果明天业务要在支付前再加一道“反洗钱校验”，你是打算挨个打开十几个渠道 Service 逐一复制粘贴，还是只在父类骨架里加一行就让全渠道同时生效？
