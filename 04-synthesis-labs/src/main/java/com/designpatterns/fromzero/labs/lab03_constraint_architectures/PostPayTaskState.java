package com.designpatterns.fromzero.labs.lab03_constraint_architectures;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【新手提示】本文件只是用来记账的辅助道具（存着订单、库存、积分和执行记录），
 * 先不用细看里面的并发保护写法，直接看外面 4 套架构怎么调用它就行。
 */
public class PostPayTaskState {

    // 订单号
    private final String orderId;
    // 订单原价金额
    private final double orderAmount;
    // 买家要买几件货
    private final int quantity;
    // 货架当前剩余库存
    private final AtomicInteger stock;
    // 买家当前积分
    private final AtomicInteger points;
    // 发给买家的通知记录
    private final List<String> notifications = new CopyOnWriteArrayList<>();
    // 财务审计记账记录
    private final List<String> auditLogs = new CopyOnWriteArrayList<>();
    // 测试用的“捣蛋开关”：设为 true 会故意让记账这一步出错，用来观察出错后倒着退回的过程
    private volatile boolean failAudit;

    public PostPayTaskState(String orderId, double orderAmount, int quantity, int initialStock, int initialPoints) {
        this.orderId = orderId;
        this.orderAmount = orderAmount;
        this.quantity = quantity;
        this.stock = new AtomicInteger(initialStock);
        this.points = new AtomicInteger(initialPoints);
    }

    public String getOrderId() {
        return orderId;
    }

    public double getOrderAmount() {
        return orderAmount;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getStock() {
        return stock.get();
    }

    // 扣库存：货够就扣掉并返回 true，不够就返回 false（里面带了防多人抢超卖的小保护，先不用细看写法）
    public boolean tryDeductStock() {
        while (true) {
            int current = stock.get();
            if (current < quantity) {
                return false;
            }
            if (stock.compareAndSet(current, current - quantity)) {
                return true;
            }
        }
    }

    // 出错回退时：把刚才扣掉的库存还回去
    public void restoreStock() {
        stock.addAndGet(quantity);
    }

    public int getPoints() {
        return points.get();
    }

    // 给买家加上积分
    public void addPoints(int pointsToAdd) {
        points.addAndGet(pointsToAdd);
    }

    // 出错回退时：把刚才多加的积分扣回来
    public void deductPoints(int pointsToDeduct) {
        points.addAndGet(-pointsToDeduct);
    }

    // 记一条发给买家的通知
    public void addNotification(String message) {
        notifications.add(message);
    }

    public List<String> getNotifications() {
        return List.copyOf(notifications);
    }

    // 记一条财务审计流水
    public void addAuditLog(String entry) {
        auditLogs.add(entry);
    }

    public List<String> getAuditLogs() {
        return List.copyOf(auditLogs);
    }

    public boolean isFailAudit() {
        return failAudit;
    }

    public void setFailAudit(boolean failAudit) {
        this.failAudit = failAudit;
    }
}
