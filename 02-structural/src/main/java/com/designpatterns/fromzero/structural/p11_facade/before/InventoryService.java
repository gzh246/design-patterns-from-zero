package com.designpatterns.fromzero.structural.p11_facade.before;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【角色自我介绍 · 反面教材版 · 子系统 1】嗨，我是智能家居里的 1 号电器——“仓库库存管家”！
 * 我有两个小抽屉：一个装货架上还能卖的货（availableStock），一个装客人占着准备付钱的货（lockedStock）。
 * 买东西必须按我的规矩来：先锁库存（lockStock），等付完钱再扣掉锁住的库存（deductLockedStock）！
 * 要是没有“一键按钮”（门面）帮着按顺序操作，外人很容易记错步骤把我的规矩搞乱！
 */
public class InventoryService {
    // 货架上目前还能卖的现货数量：商品编号 -> 剩余件数
    private final Map<String, Integer> availableStock = new HashMap<>();
    // 已被下单占住、等待付完钱正式出库的锁定数量
    private final Map<String, Integer> lockedStock = new HashMap<>();
    // 全局动作录像带：每干完一件事就往里记一笔，方便最后复盘顺序对不对
    private final List<String> trace;

    public InventoryService(Map<String, Integer> initialStock, List<String> trace) {
        this.availableStock.putAll(initialStock);
        this.trace = trace;
    }

    // 第 1 步操作：先帮这位客人把货从“货架”挪到“暂存锁货箱”，防止别人同时抢走造成超卖
    public void lockStock(String skuId, int quantity) {
        int current = availableStock.getOrDefault(skuId, 0);
        // 货架上的现货不够要买的数量，直接拉警报喊“库存不足”
        if (current < quantity) {
            throw new IllegalStateException("库存不足: " + skuId);
        }
        // 从货架减去数量，加进锁货箱
        availableStock.put(skuId, current - quantity);
        lockedStock.merge(skuId, quantity, Integer::sum);
        // 录像带记一笔：已锁货
        trace.add("INVENTORY_LOCK:" + skuId + "x" + quantity);
    }

    // 第 2 步操作：客人付完钱后，把暂存锁货箱里的货正式核销出库
    public void deductLockedStock(String skuId, int quantity) {
        int locked = lockedStock.getOrDefault(skuId, 0);
        // 严守规矩：如果调用方忘了先调 lockStock 就直接来扣货，当场翻脸报错！
        if (locked < quantity) {
            throw new IllegalStateException("未先锁定库存直接扣减: " + skuId);
        }
        // 把锁货箱里的相应件数正式消掉，并录进录像带
        lockedStock.put(skuId, locked - quantity);
        trace.add("INVENTORY_DEDUCT:" + skuId + "x" + quantity);
    }

    public int getAvailableStock(String skuId) {
        return availableStock.getOrDefault(skuId, 0);
    }
}
