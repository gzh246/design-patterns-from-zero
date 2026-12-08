package com.designpatterns.fromzero.katas.kata04_checkout_chain.reference;

/**
 * 【第 4 关参考答案 · 下单安检档案袋】
 * 整条责任链里传递的“密封文件夹”：用 Java 的 record 包装，
 * 保证档案袋从第 1 位安检员传到第 6 位安检员的路上，任何一关都只能“看”，不能偷偷篡改里面的数据！
 *
 * @param userId          顾客账号 ID
 * @param loggedIn        当前是否已登录
 * @param shippingAddress 快递收货地址
 * @param skuId           购买商品货号
 * @param quantity        购买件数
 * @param availableStock  仓库现货库存
 * @param userLimit       单人限购件数
 * @param riskScore       风控系统风险分（>= 80 触发拦截）
 */
public record CheckoutRequest(
        String userId,
        boolean loggedIn,
        String shippingAddress,
        String skuId,
        int quantity,
        int availableStock,
        int userLimit,
        int riskScore
) {
}
