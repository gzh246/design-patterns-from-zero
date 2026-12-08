package com.designpatterns.fromzero.katas.kata05_order_state.starter;

import java.util.ArrayList;
import java.util.List;

/**
 * 【第 5 关练手场 · “漏洞百出”的字符串状态订单（请在这里动手重构）】
 * 你好呀！我是一笔追踪物流进度的电商订单，一共要经历 5 种状态：
 * UNPAID（待支付） -> PAID（已支付） -> SHIPPED（已发货） -> COMPLETED（已完成），
 * 以及中途取消后的 CANCELLED（已取消）。
 * 可我现在只拿一个光秃秃的字符串 status 配上零散的 if 凑合管状态，闹出了四大离谱事故：
 * 1. 还没付钱（UNPAID）点“发货”，仓库居然真把货白白寄出去了！
 * 2. 快递已经在路上了（SHIPPED），点“取消”居然直接变取消了！
 * 3. 已经取消作废的订单（CANCELLED），点“支付”居然死灰复燃重新收钱！
 * 4. 连货都没发，点“确认收货”居然也能直接变完成！
 */
public class OrderContext {

    // 订单号用 final 锁死，下好单就不会变
    private final String orderId;
    // TODO [给你的小线索]: 祸根就在这行裸字符串！靠“黑名单排除法”在 4 个方法里东补一个 if、西补一个 if，永远容易漏掉某种状态！
    // TODO [给你的小线索]: 试试“状态模式”：先建一个 OrderState 接口定义 pay/ship/confirmDelivery/cancel 四个按钮，
    // 再把 5 种状态做成 5 张独立的“状态卡片”类，让当前手里的卡片自己决定按每个按钮该切换哪张新卡片，还是直接报错拒绝！
    private String status = "UNPAID";
    // 记录订单每一次状态变化的流水账本（比如 "PAY -> PAID"）
    private final List<String> transitionLog = new ArrayList<>();

    public OrderContext(String orderId) {
        // 建单安检：订单号不能为空或纯空格
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("订单号不能为空");
        }
        this.orderId = orderId;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return status;
    }

    public void pay() {
        // 漏洞 1：这里只拦住了已经 "PAID" 的单子！
        // TODO [给你的小线索]: 那如果订单已经发货（SHIPPED）、已完成（COMPLETED）或已取消（CANCELLED），还能重新付钱吗？
        // 只有 UNPAID（待支付）这一张卡片才应该允许付钱哦！
        if ("PAID".equals(status)) {
            throw new IllegalStateException("订单已支付，请勿重复支付");
        }
        this.status = "PAID";
        transitionLog.add("PAY -> PAID");
    }

    public void ship() {
        if ("CANCELLED".equals(status) || "COMPLETED".equals(status)) {
            throw new IllegalStateException("当前状态不可发货: " + status);
        }
        // 漏洞 2（最惨白嫖事故！）：只排除了取消和完成，偏偏漏了“还没付钱 UNPAID”和“已经发过货 SHIPPED”！
        // 结果顾客一分钱没付，点一下 ship() 仓库就傻傻发货了！
        // TODO [给你的小线索]: 换成“白名单思维 + 状态卡片”：只有 PaidState 卡片允许 ship() 并切到 ShippedState，
        // 其他 4 张卡片的 ship() 统统直接抛 IllegalStateException，想漏都漏不掉！
        this.status = "SHIPPED";
        transitionLog.add("SHIP -> SHIPPED");
    }

    public void confirmDelivery() {
        // 漏洞 3：只排除了已取消，结果还没付钱（UNPAID）、还没发货（PAID）甚至已完成（COMPLETED）都能硬点确认收货！
        // TODO [给你的小线索]: 现实里只有快递发在路上了（SHIPPED），顾客才应该能点“确认收货”变成 COMPLETED！
        if ("CANCELLED".equals(status)) {
            throw new IllegalStateException("已取消订单不可确认收货");
        }
        this.status = "COMPLETED";
        transitionLog.add("CONFIRM -> COMPLETED");
    }

    public void cancel() {
        // 漏洞 4：只排除了已完成，结果已经发货在路上的快递（SHIPPED）和早就被取消的单子（CANCELLED）都能再取消一次！
        // TODO [给你的小线索]: 只有还没发货前的 UNPAID 和 PAID 才允许直接取消；且非法操作报错时，绝不能弄脏原状态和 transitionLog！
        if ("COMPLETED".equals(status)) {
            throw new IllegalStateException("已完成订单不可取消");
        }
        this.status = "CANCELLED";
        transitionLog.add("CANCEL -> CANCELLED");
    }

    public List<String> getTransitionLog() {
        return List.copyOf(transitionLog);
    }
}
