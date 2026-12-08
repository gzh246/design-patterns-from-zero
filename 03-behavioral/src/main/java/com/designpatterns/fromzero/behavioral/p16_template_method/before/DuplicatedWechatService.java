package com.designpatterns.fromzero.behavioral.p16_template_method.before;

import java.util.ArrayList;
import java.util.List;

/**
 * 【角色自我介绍】我是改造前的“自己手抄配方的微信支付”（反面教材之二）。
 *
 * 生活比喻：我也把做蛋糕的整套步骤原封不动复制粘贴了一遍，
 * 只有中间“放果酱”（调微信扣款）那一小行跟支付宝不一样。
 * 这次新增“安全风控”时也恰好记得改了我，但复制粘贴埋下的隐患迟早会出事！
 */
public class DuplicatedWechatService {

    /** 又把几乎一模一样的 6 步流程抄写了一遍。 */
    public List<String> pay(String orderId, double amount) {
        // 第 1 步：同样先检查金额必须大于 0
        if (amount <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }
        List<String> steps = new ArrayList<>();
        steps.add("VALIDATE:" + orderId);           // 校验参数（和支付宝一模一样）
        steps.add("CREATE_PAY_ORDER:" + orderId);   // 创建支付单（和支付宝一模一样）
        steps.add("RISK_CHECK:" + orderId);         // 安全风控（这次也记得补上了）
        steps.add("CALL_WECHAT:" + orderId);        // 唯一有区别的一步：调用微信扣款
        steps.add("HANDLE_CALLBACK:" + orderId);    // 处理支付回执（又一样）
        steps.add("UPDATE_STATUS_PAID:" + orderId); // 更新订单状态（又一样）
        return steps;
    }
}
