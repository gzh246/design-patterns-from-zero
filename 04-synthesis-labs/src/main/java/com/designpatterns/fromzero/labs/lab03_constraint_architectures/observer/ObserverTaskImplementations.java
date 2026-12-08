package com.designpatterns.fromzero.labs.lab03_constraint_architectures.observer;

import com.designpatterns.fromzero.labs.lab03_constraint_architectures.PostPayTaskState;

/**
 * 【角色自我介绍】四个听大喇叭干活的“观察者小帮手工厂”
 *
 * 这里一口气造出了 4 位各自为战的小帮手：扣库存、发通知、加积分、记审计账。
 * 只要把它们都订阅到大喇叭 PostPayEventBus 上，广播一响它们就分头行动，
 * 就算 1 号小帮手（扣库存）货不够报错摔倒了，2、3、4 号小帮手照样欢欢喜喜把活干完！
 */
public class ObserverTaskImplementations {

    // 这是一个专门生产小帮手的工具箱，不需要被人 new 出来
    private ObserverTaskImplementations() {
    }

    /**
     * 造出 1 号小帮手：库存管理员（听见付款广播就去货架扣货）。
     */
    public static PostPayObserver inventoryObserver() {
        return new PostPayObserver() {
            @Override
            public String name() {
                // 报出代号：我是管库存的
                return "INVENTORY";
            }

            @Override
            public void onPaymentSucceeded(PostPayTaskState state) {
                // 试着从货架扣走对应件数；要是货架上不够，就抛异常“摔倒”（广播站会接住，不拖累别人）
                if (!state.tryDeductStock()) {
                    throw new IllegalStateException("库存不足");
                }
            }
        };
    }

    /**
     * 造出 2 号小帮手：短信通知员（听见付款广播就给买家发一条好消息）。
     */
    public static PostPayObserver notificationObserver() {
        return new PostPayObserver() {
            @Override
            public String name() {
                // 报出代号：我是发通知的
                return "NOTIFICATION";
            }

            @Override
            public void onPaymentSucceeded(PostPayTaskState state) {
                // 往买家的通知箱塞一条“PAY_OK:订单号”的付款成功提示
                state.addNotification("PAY_OK:" + state.getOrderId());
            }
        };
    }

    /**
     * 造出 3 号小帮手：积分发放员（听见付款广播就按订单金额给买家涨积分）。
     */
    public static PostPayObserver pointsObserver() {
        return new PostPayObserver() {
            @Override
            public String name() {
                // 报出代号：我是发积分的
                return "POINTS";
            }

            @Override
            public void onPaymentSucceeded(PostPayTaskState state) {
                // 花一块钱送一分（四舍五入），直接加进大账本里
                state.addPoints((int) Math.round(state.getOrderAmount()));
            }
        };
    }

    /**
     * 造出 4 号小帮手：财务记账员（听见付款广播就在审计日记里记一笔）。
     */
    public static PostPayObserver auditObserver() {
        return new PostPayObserver() {
            @Override
            public String name() {
                // 报出代号：我是记审计账的
                return "AUDIT";
            }

            @Override
            public void onPaymentSucceeded(PostPayTaskState state) {
                // 在审计日记本里落下一行“AUDIT:订单号”的凭证
                state.addAuditLog("AUDIT:" + state.getOrderId());
            }
        };
    }
}
