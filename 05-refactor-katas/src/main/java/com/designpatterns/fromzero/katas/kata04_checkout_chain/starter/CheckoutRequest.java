package com.designpatterns.fromzero.katas.kata04_checkout_chain.starter;

/**
 * 【第 4 关练手场 · 下单安检档案袋】
 * 你好呀！顾客点击“提交订单”时，系统会把这笔下单的所有信息装进我这个 record（塑封档案袋）里，
 * 准备拿去给一排安检员逐个核查。
 *
 * @param userId          下单顾客的账号 ID（比如 "USR-10"）
 * @param loggedIn        顾客现在登录账号了吗（true 已登录，false 没登录）
 * @param shippingAddress 填好的快递收货地址
 * @param skuId           要买的商品货号
 * @param quantity        顾客想买多少件
 * @param availableStock  仓库里现在还剩多少件现货库存
 * @param userLimit       这位顾客最多限购多少件（防止被一个人扫空）
 * @param riskScore       风控系统打出的风险分（0～100，分数越高越可疑，达到 80 分就触发拦截）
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
