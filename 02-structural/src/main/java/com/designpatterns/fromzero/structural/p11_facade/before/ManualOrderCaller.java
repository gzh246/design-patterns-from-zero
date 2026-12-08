package com.designpatterns.fromzero.structural.p11_facade.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是家里没装“一键回家按钮”时，每天累得团团转的手动开关操作员！
 * 每次下单，我都得自己硬背 4 个电器（库存、支付、物流、积分）的开关顺序和善后规则——
 * 只要换个同事来写下单入口，十有八九就会像下面这两个方法一样：
 * 要么按错顺序（没付钱就发货、出事还忘解锁库存），要么直接漏掉一两个电器开关，引发严重线上事故！
 */
public class ManualOrderCaller {

    /**
     * 【翻车案例 1：按错顺序 + 出事不善后】
     * 把 4 个子系统全暴露给调用方自己传参编排，结果调用方把“发货”和“付钱”顺序写反了！
     */
    public void placeOrderMisordered(
            InventoryService inventoryService,
            PaymentService paymentService,
            ShippingService shippingService,
            PointsService pointsService,
            String orderId,
            String userId,
            String skuId,
            int quantity,
            double amount,
            String address
    ) {
        // 第 1 步（还算对）：先把货架上对应件数的商品锁进暂存箱
        inventoryService.lockStock(skuId, quantity);
        // 第 2 步（大事故！）：手一抖还没付钱就先喊物流机建单发货！
        // 物流机查完发现订单没付款，立刻在这里报错炸锅——
        // 更惨的是这里没有 try-catch 去解锁库存，刚刚锁住的商品就白白被占死在仓库里！
        shippingService.createShipment(orderId, address);
        // 下面这三行本来该依次付款、核销库存、发积分，现在因为上面炸锅根本执行不到！
        paymentService.pay(orderId, amount);
        inventoryService.deductLockedStock(skuId, quantity);
        pointsService.grantPoints(userId, amount);
    }

    /**
     * 【翻车案例 2：漏按开关】
     * 另一个入口的程序员忘了“先锁库存再扣减”的潜规则，而且连积分服务都忘了接入！
     */
    public void placeOrderMissingPointsAndLock(
            InventoryService inventoryService,
            PaymentService paymentService,
            ShippingService shippingService,
            String orderId,
            String skuId,
            int quantity,
            double amount,
            String address
    ) {
        // 跳过 lockStock 直接收钱……
        paymentService.pay(orderId, amount);
        // ……又急着通知物流建了发货单……
        shippingService.createShipment(orderId, address);
        // ……最后来扣锁住的库存时，因为根本没先锁过货，仓库直接翻脸抛异常！而且用户一分积分都没拿到！
        inventoryService.deductLockedStock(skuId, quantity);
    }
}
