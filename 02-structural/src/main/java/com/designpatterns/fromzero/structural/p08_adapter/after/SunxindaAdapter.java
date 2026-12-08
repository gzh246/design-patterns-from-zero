package com.designpatterns.fromzero.structural.p08_adapter.after;

import java.util.Objects;

/**
 * 【角色自我介绍 · 适配器模式主角】嗨，我就是出国旅游必备的“万能电源转接头”！
 * 对外实现 Shipping，让调度员像叫顺丰一样叫我；对内把改不动的顺心达工具揣在兜里。
 * 用“揣兜里（组合）”而不用继承，是因为 Java 只能继承一个父类，而且第三方类加了 final 就根本继承不了。
 */
public class SunxindaAdapter implements Shipping {
    // 把真正干活的顺心达工具揣在兜里，接到活全转手交给它办
    private final SunxindaClient client;

    // 买转接头时必须告诉它要接哪个插座；如果传了个空气（null）进来，趁早当场报错拦住，别等发货时才炸
    public SunxindaAdapter(SunxindaClient client) {
        this.client = Objects.requireNonNull(client, "client must not be null");
    }

    @Override
    public String ship(String address, double weight) {
        // 翻译第 1 步（填表）：把咱家随口喊的“地址、重量”，老老实实填进顺心达要求的 DeliveryRequest 表格
        DeliveryRequest request = new DeliveryRequest();
        request.setReceiverAddress(address);
        request.setParcelWeight(weight);

        // 翻译第 2 步（转包干活）：转接头自己不送快递，把填好的表递给兜里的顺心达真正去发货
        DeliveryResult result = client.createDelivery(request);

        // 翻译第 3 步（拆盒 + 防呆检查）：万一对方给了个空盒子或者单号没写字，绝不把烂摊子悄悄传出去，直接拉警报
        if (result == null || result.getTrackingNo() == null) {
            throw new IllegalStateException("SunxindaClient returned empty delivery result");
        }
        // 把盒子里的纯文字单号递给咱家调度员——完美翻译完成！
        return result.getTrackingNo();
    }
}
