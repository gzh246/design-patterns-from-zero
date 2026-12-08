package com.designpatterns.fromzero.structural.p11_facade.after;

import java.util.Objects;

/**
 * 【角色自我介绍 · 门面模式主角】嗨，我就是智能家居墙上的“一键回家大按钮”（下单门面）！
 * 调用方只需要按我唯一一个 placeOrder(...)，背后的锁库存、扣钱、失败解锁、核销库存、建物流、发积分全由我按顺序串起来。
 * 同时绝不封死单个开关：运维想单独查库存或补发积分时，依然可以直接调用各个子系统，互不耽误！
 */
public class OrderFacade {
    private final InventoryService inventoryService;
    private final PaymentService paymentService;
    private final ShippingService shippingService;
    private final PointsService pointsService;

    public OrderFacade(
            InventoryService inventoryService,
            PaymentService paymentService,
            ShippingService shippingService,
            PointsService pointsService
    ) {
        this.inventoryService = Objects.requireNonNull(inventoryService);
        this.paymentService = Objects.requireNonNull(paymentService);
        this.shippingService = Objects.requireNonNull(shippingService);
        this.pointsService = Objects.requireNonNull(pointsService);
    }

    // 唯一的“一键下单大按钮”：调用方按一下，里面严格按 5 步走完，还能自动善后！
    public OrderReceipt placeOrder(
            String orderId,
            String userId,
            String skuId,
            int quantity,
            double amount,
            String address
    ) {
        // 第 1 步：先把商品在仓库里锁住（占座），防止别人同时买光造成超卖
        inventoryService.lockStock(skuId, quantity);
        String txnId;
        try {
            // 第 2 步：请收银机扣款（一定要在发货前完成，不然物流机不认账！）
            txnId = paymentService.pay(orderId, amount);
        } catch (RuntimeException ex) {
            // 贴心自动善后：万一刷卡失败（比如余额不足、金额非法），立刻把第 1 步锁住的货退回货架，
            // 绝不让库存白白被锁死，然后把原始失败原因继续抛出去通知外面！
            inventoryService.unlockStock(skuId, quantity);
            throw ex;
        }
        // 第 3 步：钱稳稳到账了，通知仓库把刚刚锁住的货正式核销出库
        inventoryService.deductLockedStock(skuId, quantity);
        // 第 4 步：确认付过钱了，再启动快递机打包并生成运单号
        String trackingNo = shippingService.createShipment(orderId, address);
        // 第 5 步：最后按实付金额启动糖果机发积分——既不会漏发，也不会在付钱失败时误发！
        int grantedPoints = pointsService.grantPoints(userId, amount);
        // 把 4 个部门办妥的回执整整齐齐印在一张小票上，交给按按钮的人！
        return new OrderReceipt(orderId, txnId, trackingNo, grantedPoints);
    }
}
