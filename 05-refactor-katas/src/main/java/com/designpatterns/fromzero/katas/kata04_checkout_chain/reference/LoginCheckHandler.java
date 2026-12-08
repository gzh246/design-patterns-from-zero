package com.designpatterns.fromzero.katas.kata04_checkout_chain.reference;

/**
 * 【第 4 关参考答案 · 第 1 号安检员：登录查验员】
 * 我只专心干一件事：确认顾客已经登录账号且有合法用户 ID。
 * 为什么让我排在整条队伍最前面？因为连门都没进的游客，后面的地址、库存、风控全不用查，立刻短路最省资源！
 */
public class LoginCheckHandler extends CheckoutHandler {

    @Override
    public String stepName() {
        // 盖在本关通关卡上的印章名字
        return "LOGIN";
    }

    @Override
    protected String validate(CheckoutRequest request) {
        // 没登录，或者 userId 没填 / 全是空格 -> 返回失败原因，父类 handle() 收到后就会立刻短路叫停！
        if (!request.loggedIn() || request.userId() == null || request.userId().isBlank()) {
            return "用户未登录";
        }
        // 返回 null 代表“本关绿灯放行”，父类会自动把档案袋递给下一位安检员
        return null;
    }
}
