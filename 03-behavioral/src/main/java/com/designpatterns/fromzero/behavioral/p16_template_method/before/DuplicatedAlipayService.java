package com.designpatterns.fromzero.behavioral.p16_template_method.before;

import java.util.ArrayList;
import java.util.List;

/**
 * 【角色自我介绍】我是改造前的“自己手抄配方的支付宝”（反面教材之一）。
 *
 * 生活比喻：就像三个孩子做蛋糕，没有共用爸爸那张总配方，而是每人拿白纸把
 * “备料→建单→检查→放果酱→装盒”从头抄了一遍。后来要加“安全风控检查”，
 * 程序员记得回来帮我（支付宝）加上了，可是一旦渠道多起来，谁能保证每次都不漏抄呢？
 */
public class DuplicatedAlipayService {

    /** 从头到尾把 6 步支付流程全自己写一遍，和其他渠道重复了 5 步。 */
    public List<String> pay(String orderId, double amount) {
        // 第 1 步：检查付的钱不能小于等于 0 元
        if (amount <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }
        // 用一张清单记录走过的每一步，方便后面检查有没有漏步骤
        List<String> steps = new ArrayList<>();
        steps.add("VALIDATE:" + orderId);           // 校验参数
        steps.add("CREATE_PAY_ORDER:" + orderId);   // 创建支付单
        steps.add("RISK_CHECK:" + orderId);         // 安全风控检查（这次记得加上了）
        steps.add("CALL_ALIPAY:" + orderId);        // 真正不同的一步：调用支付宝扣款
        steps.add("HANDLE_CALLBACK:" + orderId);    // 处理支付成功回执
        steps.add("UPDATE_STATUS_PAID:" + orderId); // 把订单改成已支付
        return steps;
    }
}
