package com.designpatterns.fromzero.katas.kata04_checkout_chain.reference;

/**
 * 【第 4 关参考答案 · 第 2 号安检员：收货地址查验员】
 * 我只管这一件事：不管登录、不管库存，只盯着收货地址有没有好好填写。
 * 以后如果要升级成“检查地址是否支持配送偏远地区”，也只需要改我这一个小文件，完全不影响别关！
 */
public class AddressCheckHandler extends CheckoutHandler {

    @Override
    public String stepName() {
        // 本关盖章代号
        return "ADDRESS";
    }

    @Override
    protected String validate(CheckoutRequest request) {
        // 地址是 null 或只敲了一串空格 -> 立刻挡回，通知父类短路
        if (request.shippingAddress() == null || request.shippingAddress().isBlank()) {
            return "收货地址不能为空";
        }
        // 地址没问题，返回 null 放行给下一关（查库存）
        return null;
    }
}
