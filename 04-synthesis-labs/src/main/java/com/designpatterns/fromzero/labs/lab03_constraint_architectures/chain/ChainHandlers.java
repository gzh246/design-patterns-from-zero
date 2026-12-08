package com.designpatterns.fromzero.labs.lab03_constraint_architectures.chain;

import com.designpatterns.fromzero.labs.lab03_constraint_architectures.PostPayTaskState;

/**
 * 【角色自我介绍】四道“安检门”的制造工厂（责任链具体节点）
 *
 * 这里把支付后的 4 件小事做成了 4 道可以随便接在一起的安检门：
 * 扣库存门 → 发通知门 → 加积分门 → 记账门。
 * 规矩特别好记：门里返回 null = 绿灯放行；返回一串大字原因 = 亮红灯立刻叫停！
 */
public class ChainHandlers {

    // 这是一个专门生产安检门的工具箱，不需要被 new 出来
    private ChainHandlers() {
    }

    /**
     * 第 1 道安检门：库存检查门（最严格的把门大哥！）。
     */
    public static PostPayHandler stockHandler() {
        return new PostPayHandler() {
            @Override
            protected String stepName() {
                // 报出关卡名：库存关
                return "STOCK";
            }

            @Override
            protected String doHandle(PostPayTaskState state) {
                // 货够扣了就亮绿灯（null）放行；货不够就立刻亮红灯 "STOCK_INSUFFICIENT"，后面通知和积分统统取消！
                return state.tryDeductStock() ? null : "STOCK_INSUFFICIENT";
            }
        };
    }

    /**
     * 第 2 道安检门：发通知门（只有过了库存关才会走到这里）。
     */
    public static PostPayHandler notificationHandler() {
        return new PostPayHandler() {
            @Override
            protected String stepName() {
                // 报出关卡名：通知关
                return "NOTIFICATION";
            }

            @Override
            protected String doHandle(PostPayTaskState state) {
                // 既然前面库存扣好了，就安心给买家发“付款成功”通知，然后亮绿灯放行
                state.addNotification("PAY_OK:" + state.getOrderId());
                return null;
            }
        };
    }

    /**
     * 第 3 道安检门：加积分门（发完通知才轮到它）。
     */
    public static PostPayHandler pointsHandler() {
        return new PostPayHandler() {
            @Override
            protected String stepName() {
                // 报出关卡名：积分关
                return "POINTS";
            }

            @Override
            protected String doHandle(PostPayTaskState state) {
                // 按订单金额给买家发积分（1 块钱 1 分），然后亮绿灯放行
                state.addPoints((int) Math.round(state.getOrderAmount()));
                return null;
            }
        };
    }

    /**
     * 第 4 道安检门：财务审计记账门（最后一关）。
     */
    public static PostPayHandler auditHandler() {
        return new PostPayHandler() {
            @Override
            protected String stepName() {
                // 报出关卡名：审计关
                return "AUDIT";
            }

            @Override
            protected String doHandle(PostPayTaskState state) {
                // 如果捣蛋开关开着（模拟记账服务挂了），立刻亮红灯停下
                if (state.isFailAudit()) {
                    return "AUDIT_FAILED";
                }
                // 正常情况就在审计日记里落账，亮绿灯收工！
                state.addAuditLog("AUDIT:" + state.getOrderId());
                return null;
            }
        };
    }
}
