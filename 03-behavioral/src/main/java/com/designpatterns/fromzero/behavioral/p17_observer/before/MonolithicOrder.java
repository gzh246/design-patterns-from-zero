package com.designpatterns.fromzero.behavioral.p17_observer.before;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 【角色自我介绍】我是改造前“跑断腿的旧订单”（反面教材）。
 *
 * 生活比喻：没有校园大喇叭的时候，我一付完钱，就得自己挨家挨户去敲门通知：
 * 先跑仓库扣库存、再跑邮局发短信、再跑积分处加积分、再跑档案室记日志！
 * 哪天突然多出一个“给推荐人发返佣”的新任务，因为动作全写死在我的方法里，
 * 不拆开我的代码修改，根本没法临时加听众，也没法随时关掉某个通知！
 */
public class MonolithicOrder {

    // 这笔订单的编号
    private final String orderId;
    // 用来记录刚才挨个敲门干过的活，方便测试核对
    private final List<String> executedActions = new ArrayList<>();

    public MonolithicOrder(String orderId) {
        this.orderId = orderId;
    }

    /**
     * 付款成功后的“大包大揽”方法：把所有下游活儿都焊死在里面。
     */
    public void paySuccess(String actionExtension) {
        // 如果外面想临时加个新动作（比如返佣），不改源码根本办不到，只能报错拒绝
        if (actionExtension != null && !actionExtension.isBlank()) {
            throw new UnsupportedOperationException(
                    "Cannot dynamically attach observer '" + actionExtension + "' without editing MonolithicOrder.paySuccess()");
        }
        // 死死写死的 4 件事，少一个不行、临时多一个也不行
        executedActions.add("INVENTORY_DEDUCTED:" + orderId);
        executedActions.add("NOTIFICATION_SENT:" + orderId);
        executedActions.add("POINTS_ADDED:" + orderId);
        executedActions.add("LOG_RECORDED:" + orderId);
    }

    public List<String> getExecutedActions() {
        return Collections.unmodifiableList(executedActions);
    }
}
