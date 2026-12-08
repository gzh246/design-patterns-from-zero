package com.designpatterns.fromzero.katas.kata04_checkout_chain.reference;

/**
 * 【第 4 关参考答案 · 第 3 号安检员：仓库库存查验员】
 * 登录和地址都过关后，轮到我核对两件事：买的件数至少得是 1 件，而且不能比仓库现有库存还多！
 * 如果库存不够，我立刻返回失败原因让整条链短路，后面昂贵的风控系统就省得白忙活一趟啦。
 */
public class StockCheckHandler extends CheckoutHandler {

    @Override
    public String stepName() {
        // 本关盖章代号
        return "STOCK";
    }

    @Override
    protected String validate(CheckoutRequest request) {
        // 买 0 件/负数件，或者要买的件数大于仓库现货 -> 拦下！
        if (request.quantity() <= 0 || request.quantity() > request.availableStock()) {
            return "库存不足或购买数量非法";
        }
        // 现货充足，放行给下一关（限购检查）
        return null;
    }
}
