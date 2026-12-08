package com.designpatterns.fromzero.behavioral.p18_chain.after;

/**
 * 【角色自我介绍】我是游乐园安检里的“安全风控保安门”（具体安检门之一）。
 *
 * 生活比喻：我火眼金睛专门抓高风险黄牛和盗刷单。平时可以排在最后压轴，
 * 到了抢购秒杀高峰期，还能把我一键挪到最前面当第一道门，一秒把黄牛挡在门外！
 */
public class RiskHandler extends OrderHandler {

    @Override
    public OrderResult handle(OrderRequest request) {
        // 盖上 "RISK" 风控印章
        request.recordStep("RISK");
        if (request.isHighRisk()) {
            // 发现高风险异常？立刻拦下“不准进！”，保护商城安全
            return OrderResult.fail("交易存在风险", request.getTrace());
        }
        // 安全过关，递给下一道门（如果我正好是最后一道门，就会顺势正式建单啦！）
        return handleNext(request);
    }
}
