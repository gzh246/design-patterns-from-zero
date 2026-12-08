# Kata 02：膨胀券里氏替换与资损防线（LSP）

> 对应公众号 **`#02-下 | 七大设计原则：LSP 膨胀券资损事故`**

## 问题描述

大促期间运营上了“膨胀券”——25 元优惠券膨胀 2 倍变成 50 元。用户拿它买了一件 30 元的商品，结果钱包余额非但没扣钱，反而从 `100.0` 倒涨到了 `120.0`！

打开 `starter/` 查看原因：

1. `InflationCoupon.applyDiscount(30.0)` 直接返回 `30.0 - 50.0 = -20.0`，破坏了 `Coupon`「折后应付金额必须 `>= 0`」的后置条件契约（LSP 违背）。
2. `UserWallet.deduct(-20.0)` 没有任何非负与余额校验，导致扣负款变成加钱。
3. `CouponCheckoutService` 盲目信任任意 `Coupon` 子类的返回值，未在边界封口。

## 重构约束

- 只修改 `kata02_liskov_coupon/starter/` 下的源码，不改动任何测试文件。
- 保持 `Coupon`、`FixedAmountCoupon`、`PercentDiscountCoupon`、`InflationCoupon`、`UserWallet`、`CheckoutSummary`、`CouponCheckoutService` 的公开签名完全兼容。

## 验收标准

1. **LSP 后置条件守恒**：`30.0` 元商品使用膨胀为 `50.0` 元的 `InflationCoupon` 时，应付金额必须封底为 `0.0`，钱包余额保持 `100.0` 不变。
2. **所有子类型契约一致**：满减券、折扣券、膨胀券以及外部自定义 `Coupon` 均不能返回负数应付金额；异常参数（负金额、非法折扣率 `(0,1]` 之外、余额不足、负扣款）均抛出对应异常（`IllegalArgumentException` / `IllegalStateException`）。
3. **防御纵深**：`UserWallet.deduct` 严禁接受负数；`CouponCheckoutService` 在结算边界兜底保护资金安全。

## 提示（Hints）

- 里氏替换原则的核心不只是“能继承同一个接口”，而是**子类不能削弱父类型的后置条件承诺**（`payable >= 0`）。
- 优惠券内部自己做好 `Math.max(0.0, ...)`，同时钱包与结算服务各自守住自己的不变量边界。

## 代码与测试导航

- **动手起点（`starter/`）**：[`InflationCoupon.java`](starter/InflationCoupon.java) | [`UserWallet.java`](starter/UserWallet.java) | [`CouponCheckoutService.java`](starter/CouponCheckoutService.java)
- **验收测试（通关标准）**：[`Kata02StarterAcceptanceTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata02_liskov_coupon/Kata02StarterAcceptanceTest.java)（坏味道复现：[`Kata02StarterSmellTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata02_liskov_coupon/Kata02StarterSmellTest.java)）
- **参考解法（通关后再对照 `reference/`）**：[`InflationCoupon.java`](reference/InflationCoupon.java) | [`UserWallet.java`](reference/UserWallet.java) | [`CouponCheckoutService.java`](reference/CouponCheckoutService.java) | [`Kata02ReferenceAcceptanceTest.java`](../../../../../../../test/java/com/designpatterns/fromzero/katas/kata02_liskov_coupon/Kata02ReferenceAcceptanceTest.java)

## 验证命令

```bash
mvn -B -pl 05-refactor-katas test -Pverify-starter -Dtest=Kata02StarterAcceptanceTest
```

## 通关后自检一问

> 既然 `InflationCoupon` 已经自己做了 `Math.max(0.0, ...)`，为什么 `CouponCheckoutService` 和 `UserWallet` 还要各自再挡一层？如果你接手一个大型多人协作项目，这两道“看似重复”的防线各自防的是什么风险？
