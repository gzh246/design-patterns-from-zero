package com.designpatterns.fromzero.labs.lab02_four_wrappers.facade;

import java.util.ArrayList;
import java.util.List;

/**
 * 【辅助道具，先不用细看】幕后小帮手 2 号：管打包出库的“仓库搬货员”（子系统）
 *
 * 它是门面大按钮背后的第二个部门：收到通知就把“哪个订单要发几件什么货”写进出库小本本里。
 * 有了门面 FulfillmentFacade，外面的人不用记着先找库存再找仓库，按一下大按钮全自动跑完。
 */
public class WarehouseSubsystem {

    // 仓库的出库小本本：把每一笔准备打包发走的清单都记下来
    private final List<String> dispatches = new ArrayList<>();

    // 通知仓库捡货打包，顺手在出库小本本里留下一行记录
    public void notifyWarehouse(String orderId, String sku, int qty) {
        dispatches.add(orderId + ":" + sku + "x" + qty);
    }

    public List<String> getDispatches() {
        return List.copyOf(dispatches);
    }
}
