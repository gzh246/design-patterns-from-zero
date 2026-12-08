package com.designpatterns.fromzero.behavioral.p18_chain.after;

/**
 * 【角色自我介绍】我是游乐园安检里的“收货地址核对门”（具体安检门之一）。
 *
 * 生活比喻：我不管你买了啥、买多少，只专心看一眼通关表上“收货地址”填没填好。
 * 没填地址快递员找不到你家，当场拦下让你补填；填好了就送去下一道安检门！
 */
public class AddressHandler extends OrderHandler {

    @Override
    public OrderResult handle(OrderRequest request) {
        // 在通关表上盖一个 "ADDRESS" 印章
        request.recordStep("ADDRESS");
        if (!request.isHasAddress()) {
            // 地址是空的？立刻拦下返回失败，后面几道门不用再白费功夫
            return OrderResult.fail("请填写收货地址", request.getTrace());
        }
        // 地址没问题，递给下一道门（next）继续检票
        return handleNext(request);
    }
}
