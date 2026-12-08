package com.designpatterns.fromzero.structural.p11_facade.before;

import java.util.List;

/**
 * 【角色自我介绍 · 反面教材版 · 子系统 3】嗨，我是智能家居里的 3 号电器——“快递打包发货机”！
 * 我有一条死规矩：绝不能白白把货发给没付钱的人！
 * 所以每次有人按我开机发货，我都会先去问 2 号收银机（paymentService）：“这单付过钱没？”
 * 如果没有“一键按钮”管住先后顺序，调用方一迷糊在付钱前先按了我，我当场就会拉警报罢工！
 */
public class ShippingService {
    // 必须连着收银机，发货前要核对有没有盖“已付款”红章
    private final PaymentService paymentService;
    // 动作录像带：记下物流单创建的时间点
    private final List<String> trace;

    public ShippingService(PaymentService paymentService, List<String> trace) {
        this.paymentService = paymentService;
        this.trace = trace;
    }

    // 创建物流发货单，返回 "SHIP-订单号"
    public String createShipment(String orderId, String address) {
        // 生死红线检查：先查收银机！没付钱就想让我发货？门都没有，直接报错拦住！
        if (!paymentService.isPaid(orderId)) {
            throw new IllegalStateException("订单尚未支付，禁止创建物流单: " + orderId);
        }
        // 确认钱到账了，录像带记一笔，打印物流运单号交差
        trace.add("SHIPPING_CREATED:" + orderId);
        return "SHIP-" + orderId;
    }
}
