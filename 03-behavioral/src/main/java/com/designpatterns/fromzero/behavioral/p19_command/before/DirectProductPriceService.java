package com.designpatterns.fromzero.behavioral.p19_command.before;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【角色自我介绍】我是改造前“拿圆珠笔直接涂改价签的粗心服务”（反面教材）。
 *
 * 生活比喻：没有“点菜小票 + 橡皮擦”时，我每次改价都是直接拿圆珠笔把旧价格涂黑写新价。
 * 一旦店员手一抖把 99 块误写成 9.9 块，既没有留下一张记录过这件事的小票，
 * 也没有偷偷记下改之前的原价是 99，想反悔撤回？压根做不到！
 */
public class DirectProductPriceService {

    // 商品价签本：左边是商品编号，右边是当前卖多少钱
    private final Map<String, Double> prices = new HashMap<>();

    /** 给商品贴上最初的原价标签。 */
    public void initPrice(String skuId, double price) {
        prices.put(skuId, price);
    }

    /** 粗暴改价：直接用新价格把旧价格覆盖掉，原价瞬间消失得无影无踪！ */
    public void updatePrice(List<String> skuIds, double newPrice) {
        for (String skuId : skuIds) {
            // 哎呀！老价格没留底就被盖掉了，手抖改错了也擦不回去了
            prices.put(skuId, newPrice);
        }
    }

    /** 查一下某件商品现在的标价；如果没找到这件商品就直接报错提醒。 */
    public double getPrice(String skuId) {
        Double value = prices.get(skuId);
        // 找不到对应的商品编号，立刻抛出异常提醒
        if (value == null) {
            throw new IllegalArgumentException("Unknown SKU: " + skuId);
        }
        return value;
    }

    /** 很诚实地承认：这种直接覆盖改价的做法，根本不支持“撤销/后悔药”。 */
    public boolean supportsUndo() {
        return false;
    }
}
