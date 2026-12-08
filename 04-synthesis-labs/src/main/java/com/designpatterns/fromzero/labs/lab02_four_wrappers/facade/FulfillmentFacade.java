package com.designpatterns.fromzero.labs.lab02_four_wrappers.facade;

import com.designpatterns.fromzero.labs.lab02_four_wrappers.Shipping;

import java.util.Objects;

/**
 * 【角色自我介绍】一键发货的“大按钮”（门面模式 Facade）
 *
 * 四个“穿外套”模式之一——它穿外套的理由是“把一堆杂活收成一个大按钮，让人省心”！
 *
 * 如果没有这个大按钮，外面的人想发一笔货，得自己跑三个部门：
 * 1. 先跑去库存室留货 → 2. 再跑去仓库喊人打包 → 3. 最后找快递寄走，顺序还不能错！
 * 现在有了门面，外面的人只要按一下 shipOrder 这个大按钮，背后三件事全帮着一条龙办妥。
 */
public class FulfillmentFacade {

    // 门面背后藏着的第 1 个部门：管货架的点货管理员
    private final InventorySubsystem inventory;
    // 门面背后藏着的第 2 个部门：管打包出库的仓库搬货员
    private final WarehouseSubsystem warehouse;
    // 门面背后藏着的第 3 个部门：发货服务（里面甚至可以套着 代理+装饰器+适配器 整套叠叠乐）
    private final Shipping shipping;

    public FulfillmentFacade(InventorySubsystem inventory,
                             WarehouseSubsystem warehouse,
                             Shipping shipping) {
        // 把背后帮忙干活的三个部门一次性请到位，缺一个都不行
        this.inventory = Objects.requireNonNull(inventory, "inventory must not be null");
        this.warehouse = Objects.requireNonNull(warehouse, "warehouse must not be null");
        this.shipping = Objects.requireNonNull(shipping, "shipping must not be null");
    }

    public String shipOrder(String orderId, String sku, int qty, String address, double weightKg) {
        // 一条龙第 1 步：先让库存管理员去留货，要是货号不对或数量不够就立刻停下报错
        if (!inventory.reserveStock(sku, qty)) {
            throw new IllegalArgumentException("库存扣减失败: sku=" + sku + ", qty=" + qty);
        }
        // 一条龙第 2 步：货留好了，马上通知仓库搬货员照单子打包准备出库
        warehouse.notifyWarehouse(orderId, sku, qty);
        // 一条龙第 3 步：最后把包好的包裹交给快递寄走，不管快递里套了几层外套，门面照单全收
        return shipping.ship(orderId, address, weightKg);
    }
}
