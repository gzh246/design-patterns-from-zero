package com.designpatterns.fromzero.structural.p11_facade.after;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【角色自我介绍 · 门面重构版 · 子系统 1】嗨，我是幕后的 1 号智能电器——“仓库库存管家”！
 * 有了门面按钮（OrderFacade）统一指挥之后，我多配了一个“退货放回货架”按钮（unlockStock）：
 * 平时按门面节奏先锁货再核销；万一付钱失败，门面会立刻按我的 unlockStock，把锁住的货稳稳退回货架！
 */
public class InventoryService {
    // 货架上当前可卖的现货库存（商品编号 -> 件数）
    private final Map<String, Integer> availableStock = new HashMap<>();
    // 暂存在锁货箱里、等待付完钱出库的库存（商品编号 -> 锁定件数）
    private final Map<String, Integer> lockedStock = new HashMap<>();
    // 动作录像带：按顺序记下每一次锁货、扣货和解锁，方便回头核对顺序
    private final List<String> trace;

    public InventoryService(Map<String, Integer> initialStock, List<String> trace) {
        this.availableStock.putAll(initialStock);
        this.trace = trace;
    }

    // 动作 1：先锁定库存（把现货从货架挪进锁货箱），防止多人同时下单买超
    public void lockStock(String skuId, int quantity) {
        // 查货架现有数量；如果仓库里压根没上架这个商品，按 0 件算
        int current = availableStock.getOrDefault(skuId, 0);
        // 货架上存货不够，立刻拉警报拒绝锁货
        if (current < quantity) {
            throw new IllegalStateException("库存不足: " + skuId);
        }
        // 从货架扣减可卖数，并累加进锁货箱
        availableStock.put(skuId, current - quantity);
        lockedStock.merge(skuId, quantity, Integer::sum);
        // 在录像带记一笔锁货痕迹
        trace.add("INVENTORY_LOCK:" + skuId + "x" + quantity);
    }

    // 动作 2：付款成功后正式核销锁货箱里的商品
    public void deductLockedStock(String skuId, int quantity) {
        // 先查锁货箱里到底锁了多少件
        int locked = lockedStock.getOrDefault(skuId, 0);
        // 没先锁货就想直接扣减，照样严厉拒绝对方
        if (locked < quantity) {
            throw new IllegalStateException("未先锁定库存直接扣减: " + skuId);
        }
        // 正式从锁货箱划掉出库，并录进录像带
        lockedStock.put(skuId, locked - quantity);
        trace.add("INVENTORY_DEDUCT:" + skuId + "x" + quantity);
    }

    // 动作 3（反悔善后开关）：付款失败时，由门面调用这里把刚锁住的货原封不动放回货架！
    public void unlockStock(String skuId, int quantity) {
        int locked = lockedStock.getOrDefault(skuId, 0);
        // 最多只退回实际锁住的数量（Math.min 取较小值），防止退多了把货架数字算穿
        int release = Math.min(locked, quantity);
        // 只有确实有锁着的货需要释放时才动手退回
        if (release > 0) {
            // 从锁货箱拿出来，重新加回货架可卖库存
            lockedStock.put(skuId, locked - release);
            availableStock.merge(skuId, release, Integer::sum);
            // 录像带留痕：已执行解锁补偿！
            trace.add("INVENTORY_UNLOCK:" + skuId + "x" + release);
        }
    }

    public int getAvailableStock(String skuId) {
        return availableStock.getOrDefault(skuId, 0);
    }
}
