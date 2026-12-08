package com.designpatterns.fromzero.behavioral.p16_template_method.before;

import java.util.ArrayList;
import java.util.List;

/**
 * 【角色自我介绍】我是改造前“抄配方漏掉安全检查的花呗”（事故现场反面教材）。
 *
 * 生活比喻：三个孩子各自手抄做蛋糕配方，结果爸爸后来要求“烤之前必须检查有没有坏鸡蛋（风控）”。
 * 改完支付宝和微信后，大家一忙把花呗忘在角落里了！
 * 于是花呗直接跳过安全风控扣钱——这就是把相同流程到处复制粘贴最容易惹出的大祸！
 */
public class DuplicatedHuabeiService {

    /** 惨案演示：看起来很像另外两个渠道，却悄悄少了一步关键的安全风控！ */
    public List<String> pay(String orderId, double amount) {
        // 第 1 步：检查金额大于 0
        if (amount <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }
        List<String> steps = new ArrayList<>();
        steps.add("VALIDATE:" + orderId);           // 校验参数
        steps.add("CREATE_PAY_ORDER:" + orderId);   // 创建支付单
        // 哎呀！出事故的地方：这里漏掉了 RISK_CHECK（安全风控检查），坏人刷大额也能直接扣款！
        steps.add("CALL_HUABEI:" + orderId);        // 直接调花呗扣款了
        steps.add("HANDLE_CALLBACK:" + orderId);    // 处理支付回执
        steps.add("UPDATE_STATUS_PAID:" + orderId); // 更新订单状态
        return steps;
    }
}
