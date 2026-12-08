package com.designpatterns.fromzero.behavioral.p18_chain.after;

/**
 * 【角色自我介绍】我是游乐园安检里的“限购计数安检门”（具体安检门之一）。
 *
 * 生活比喻：好东西要大家分着买，我专门盯着每人限购几件。
 * 哪次特殊活动不需要限购时，拼装安检长龙只要干脆不把我放进去就行，谁也不用改我的代码！
 */
public class LimitHandler extends OrderHandler {

    @Override
    public OrderResult handle(OrderRequest request) {
        // 盖上 "LIMIT" 查验印章
        request.recordStep("LIMIT");
        if (request.getQuantity() > request.getPurchaseLimit()) {
            // 想买的件数超过了每人限购上限？当场拦下不准进！
            return OrderResult.fail("超出限购数量", request.getTrace());
        }
        // 购买数量守规矩，递给下一道门（next）
        return handleNext(request);
    }
}
