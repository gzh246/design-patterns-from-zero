package com.designpatterns.fromzero.labs.lab02_four_wrappers.facade;

/**
 * 【辅助道具，先不用细看】幕后小帮手 1 号：管库存的“点货管理员”（子系统）
 *
 * 它是门面大按钮背后默默干活的三个部门之一，只负责一件事：检查货架上还有没有货并先把货留出来。
 * 有了门面 FulfillmentFacade，外面的人就不用亲自跑来找它打交道啦。
 */
public class InventorySubsystem {

    // 预留库存：只要商品编号不为空、而且要买的数量大于 0，就算成功把货留出来
    public boolean reserveStock(String sku, int qty) {
        return sku != null && !sku.isBlank() && qty > 0;
    }
}
