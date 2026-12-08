package com.designpatterns.fromzero.katas.kata04_checkout_chain.reference;

/**
 * 【第 4 关参考答案 · 第 4 号安检员：单人限购查验员】
 * 热门盲盒、限量球鞋经常规定“每人最多买 N 件”，我专门负责盯紧顾客这次有没有超买！
 * 独立成类后，就算某天运营想临时关闭“限购检查”，只需在组装链条时不加我就行，干干净净！
 */
public class LimitCheckHandler extends CheckoutHandler {

    @Override
    public String stepName() {
        // 本关盖章代号
        return "LIMIT";
    }

    @Override
    protected String validate(CheckoutRequest request) {
        // 想买的件数超过该用户的限购额度 -> 返回拦截提示
        if (request.quantity() > request.userLimit()) {
            return "超出单人限购数量";
        }
        // 在限购范围内，放行给下一关（风控雷达）
        return null;
    }
}
