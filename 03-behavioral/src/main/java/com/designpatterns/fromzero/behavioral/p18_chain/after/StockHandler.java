package com.designpatterns.fromzero.behavioral.p18_chain.after;

/**
 * 【角色自我介绍】我是游乐园安检里的“仓库库存安检门”（具体安检门之一）。
 *
 * 生活比喻：我手边连着仓库货架，专门对比“货架剩下的数量”和“顾客想买的数量”。
 * 要是货不够卖，当场拦住说没货了，后面的限购门、风控门连眼睛都不用睁！
 */
public class StockHandler extends OrderHandler {

    @Override
    public OrderResult handle(OrderRequest request) {
        // 盖上 "STOCK" 查验印章
        request.recordStep("STOCK");
        if (request.getStock() < request.getQuantity()) {
            // 剩下的货比想买的少？当场喊停拦下，后面关卡统统跳过！
            return OrderResult.fail("商品库存不足", request.getTrace());
        }
        // 货源充足，放行并递给下一道门（next）
        return handleNext(request);
    }
}
