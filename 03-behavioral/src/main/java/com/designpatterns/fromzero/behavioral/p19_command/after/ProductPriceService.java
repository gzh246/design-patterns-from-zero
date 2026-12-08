package com.designpatterns.fromzero.behavioral.p19_command.after;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 【角色自我介绍】我是店里真正管价签的“货架价格管理员”（命令的接收者）。
 *
 * 生活比喻：小票只是写着指令的纸条，真正拿着笔去货架上拍照留底、贴新价签、
 * 或者照着旧照片恢复原价的人就是我！
 */
public class ProductPriceService {

    // 货架价签总表：记着每个商品编号卖多少钱
    private final Map<String, Double> prices = new LinkedHashMap<>();

    /** 给一件新上架的商品标好初始原价。 */
    public void initPrice(String skuId, double price) {
        prices.put(skuId, price);
    }

    /** 查一件商品当前的标价；如果货架上根本没这件货，立刻报错提醒。 */
    public double getPrice(String skuId) {
        Double value = prices.get(skuId);
        // 查不到价格说明传了个不存在的商品号，立刻报错防止静默出错
        if (value == null) {
            throw new IllegalArgumentException("Unknown SKU: " + skuId);
        }
        return value;
    }

    /** 给这批商品的当前价签拍一张“改前合影（快照）”，方便小票背面偷偷抄下来留底！ */
    public Map<String, Double> snapshotPrices(List<String> skuIds) {
        // 准备一张空白相纸，用来存每件商品改动之前的老价格
        Map<String, Double> snapshot = new LinkedHashMap<>();
        for (String skuId : skuIds) {
            // 逐个读取原价存进小本子（要是某个商品编号不存在，这里也能立刻发现）
            snapshot.put(skuId, getPrice(skuId));
        }
        return snapshot;
    }

    /** 批量贴上新价签：先确保新价格不是负数，再挨个核对商品存在后改掉价格。 */
    public void batchUpdatePrice(List<String> skuIds, double newPrice) {
        // 安全门卫：商品价格可不能改成负数（倒贴钱可不行！）
        if (newPrice < 0) {
            throw new IllegalArgumentException("Price must be non-negative: " + newPrice);
        }
        // 逐件核对并换上新标价
        for (String skuId : skuIds) {
            // 先查一遍确保商品真的存在，再安心贴上新价签
            getPrice(skuId);
            prices.put(skuId, newPrice);
        }
    }

    /** 橡皮擦恢复动作：照着小票背面抄下的老价格合影，把每个商品的价签原封不动贴回去！ */
    public void restorePrices(Map<String, Double> oldPrices) {
        // 遍历旧价格合影里的每一条记录（商品号 + 原价），一条条贴回货架
        for (Map.Entry<String, Double> entry : oldPrices.entrySet()) {
            prices.put(entry.getKey(), entry.getValue());
        }
    }
}
