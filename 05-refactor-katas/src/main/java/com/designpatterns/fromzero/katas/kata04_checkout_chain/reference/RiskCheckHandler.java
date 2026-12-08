package com.designpatterns.fromzero.katas.kata04_checkout_chain.reference;

/**
 * 【第 4 关参考答案 · 第 5 号安检员：风控雷达查验员】
 * 为什么把风控排在默认队伍的最后？因为在真实电商里，调风控算法最耗时耗钱，
 * 只有前面便宜的“登录/地址/库存/限购”全过了，才值得请出风控大雷达扫描可疑账号！
 */
public class RiskCheckHandler extends CheckoutHandler {

    @Override
    public String stepName() {
        // 本关盖章代号
        return "RISK";
    }

    @Override
    protected String validate(CheckoutRequest request) {
        // 风险分达到或超过 80 分（高危机器人/盗号嫌疑） -> 立刻拦截！
        if (request.riskScore() >= 80) {
            return "触发风控拦截";
        }
        // 风险可控，返回 null 放行（如果外面又追加了第 6 关反黄牛，父类会继续往后传！）
        return null;
    }
}
