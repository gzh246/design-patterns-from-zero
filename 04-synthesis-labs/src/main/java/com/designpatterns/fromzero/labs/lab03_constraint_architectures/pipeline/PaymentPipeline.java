package com.designpatterns.fromzero.labs.lab03_constraint_architectures.pipeline;

import java.util.ArrayList;
import java.util.List;

/**
 * 【角色自我介绍】工厂里的“传送带流水线”（架构 3：管道模式 Pipeline）
 *
 * 适用规矩（约束 3）：每一站工位都必须老老实实走完，而且上一站算出来的数字要放进托盘传给下一站接着加工！
 *
 * 对比上面的“安检门责任链”：
 * - 安检门责任链：重点是“要不要亮红灯拦人”，一拦住后面全取消；
 * - 工厂流水线管道：重点是“接力加工数据”，托盘从第 1 站一直传到最后 1 站，每站都在托盘上添新料！
 */
public class PaymentPipeline {

    // 传送带上按顺序排好队的各个加工工位
    private final List<PipelineStage> stages = new ArrayList<>();

    /**
     * 往传送带末尾再接上一个新的加工工位，并返回传送带自己方便连着写。
     */
    public PaymentPipeline addStage(PipelineStage stage) {
        stages.add(stage);
        return this;
    }

    /**
     * 开动传送带！把装满初始原料的托盘放上去，一站接一站全部加工完再送出来。
     */
    public SettlementContext execute(SettlementContext context) {
        // current 就是此刻正在传送带上往前滑的那个托盘
        SettlementContext current = context;
        for (PipelineStage stage : stages) {
            // 关键点（一站不落 + 接力加工）：没有任何中途停车的 if，
            // 上一站吐出来的托盘直接原样喂给下一站，让每一站都能拿到前面算好的数字
            current = stage.process(current);
            // 在托盘上盖一个“已通过本站”的印章
            current.recordStage(stage.name());
        }
        // 所有工位走完，把装满最终成果的托盘交还给调用方
        return current;
    }

    /**
     * 组装好默认的 4 站结算流水线：
     * 第 1 站算实付钱 → 第 2 站拿实付钱算积分 → 第 3 站拿前两站结果发通知 → 第 4 站汇总记总账。
     */
    public static PaymentPipeline defaultPostPayPipeline() {
        return new PaymentPipeline()
                // 第 1 站：扣掉库存，顺便算出“原价 - 优惠券 = 真正掏的钱”，放进托盘传给第 2 站
                .addStage(new PipelineStage() {
                    @Override
                    public String name() {
                        return "DEDUCT_STOCK_AND_CALC_ACTUAL_PAY";
                    }

                    @Override
                    public SettlementContext process(SettlementContext ctx) {
                        // 先把货架上的商品扣掉
                        ctx.getState().tryDeductStock();
                        // 算实付金额：原价减去优惠券金额，最低扣到 0 块（不能让商家倒贴钱）
                        double actual = Math.max(0.0, ctx.getState().getOrderAmount() - ctx.getDiscountAmount());
                        // 把算出来的“实付金额”放进托盘，第 2 站就等着看这个数字呢！
                        ctx.setActualPaidAmount(actual);
                        return ctx;
                    }
                })
                // 第 2 站：不能用原价算积分，必须从托盘里取出第 1 站算好的实付金额来算积分！
                .addStage(new PipelineStage() {
                    @Override
                    public String name() {
                        return "EARN_POINTS_FROM_ACTUAL_PAY";
                    }

                    @Override
                    public SettlementContext process(SettlementContext ctx) {
                        // 从托盘拿实付金额，向下取整算出应得积分（比如实付 165.0 元就送 165 分）
                        int earned = (int) Math.floor(ctx.getActualPaidAmount());
                        // 把积分写进托盘（给后面两站看），同时也真真切切加进买家大账本
                        ctx.setPointsEarned(earned);
                        ctx.getState().addPoints(earned);
                        return ctx;
                    }
                })
                // 第 3 站：同时从托盘取出第 1 站的实付钱和第 2 站的积分，拼成一条有零有整的通知发给买家
                .addStage(new PipelineStage() {
                    @Override
                    public String name() {
                        return "NOTIFY_WITH_SUMMARY";
                    }

                    @Override
                    public SettlementContext process(SettlementContext ctx) {
                        // 把订单号、实付钱、新赚积分拼成一句明白话，发到买家的通知箱
                        ctx.getState().addNotification(
                                "PAY_OK:" + ctx.getState().getOrderId()
                                        + ",paid=" + ctx.getActualPaidAmount()
                                        + ",points=" + ctx.getPointsEarned());
                        return ctx;
                    }
                })
                // 第 4 站（终点站）：把前面三站接力加工出来的全套数字汇总成总账单，写进托盘和大账本
                .addStage(new PipelineStage() {
                    @Override
                    public String name() {
                        return "AUDIT_FULL_LEDGER";
                    }

                    @Override
                    public SettlementContext process(SettlementContext ctx) {
                        // 拼出最终一句话汇总单：订单号 + 实付金额 + 获得积分
                        String summary = "order=" + ctx.getState().getOrderId()
                                + ",actual=" + ctx.getActualPaidAmount()
                                + ",points=" + ctx.getPointsEarned();
                        // 一份放进托盘带走，一份永久记进财务审计日记
                        ctx.setSummary(summary);
                        ctx.getState().addAuditLog(summary);
                        return ctx;
                    }
                });
    }
}
