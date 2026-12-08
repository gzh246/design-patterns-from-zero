package com.designpatterns.fromzero.behavioral.p18_chain.after;

/**
 * 【角色自我介绍】我是游乐园安检里的“登录查票门”（具体安检门之一）。
 *
 * 生活比喻：我站在门口只查一件事——游客是不是已经登录账号了？
 * 没登录就当场喊“不准进！”，后面的地址、库存、限购、风控门根本不用操心！
 */
public class LoginHandler extends OrderHandler {

    @Override
    public OrderResult handle(OrderRequest request) {
        // 先在通关表上盖一个 "LOGIN" 印章，表示来过我这道门啦
        request.recordStep("LOGIN");
        if (!request.isLoggedIn()) {
            // 没登录？当场拦下开红条，后面的安检门一律省力不用再查！
            return OrderResult.fail("请先登录", request.getTrace());
        }
        // 登录没问题，笑着放行，把游客递给下一道门（next）
        return handleNext(request);
    }
}
