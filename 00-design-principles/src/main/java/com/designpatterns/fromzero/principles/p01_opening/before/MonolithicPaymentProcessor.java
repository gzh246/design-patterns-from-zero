package com.designpatterns.fromzero.principles.p01_opening.before;

import java.util.ArrayList;
import java.util.List;

/**
 * 【反面教材】开篇痛点：把所有支付方式硬塞进一个“巨无霸收银台”里。
 * 你可以把它想象成一个什么活都自己硬扛的大胖子收银员：
 * 支付宝、微信、银联、花呗的算账规则全用一长串 if-else 写死在同一个方法里。
 * 以后老板只要说“加个先用后付吧”，你就得打开这个核心老代码动刀子，
 * 手一抖就可能把原本好好的支付宝或微信给改坏！
 */
public class MonolithicPaymentProcessor {

    // 记账本（List 就是一列按顺序排队的记录本）；final 表示“贴了封条”，这本账本本身不能被换成另一本
    private final List<String> auditLogs = new ArrayList<>();

    // 收钱的总入口：传入渠道名、订单号、金额、是不是 VIP 顾客，返回一张文字小票
    public String processPayment(String channel, String orderId, double amount, boolean vipUser) {
        // 第一关：先查验订单是不是胡闹——没写订单号、订单号全是空格、或者金额小于等于 0，直接拒收并报警（抛异常）
        if (orderId == null || orderId.isBlank() || amount <= 0) {
            throw new IllegalArgumentException("订单号或金额不合法");
        }

        // 把渠道名字整理干净：万一对方传了个空（null）就变成空字符串；否则去掉前后空格并全转成大写，方便后面比对
        String normalized = channel == null ? "" : channel.trim().toUpperCase();
        // 先准备一个空变量，等会儿装打印出来的支付小票
        String receipt;

        // 【痛点核心】下面这一大串 if-else 就是“一锅炖”的罪魁祸首！
        // 每新增一种新支付方式（比如“先用后付”），都必须硬挤进来改这个老方法，改完还得把老渠道全部重测一遍
        if ("ALIPAY".equals(normalized)) {
            // 支付宝默认收千分之六（0.6%）的手续费，比如 1000 元收 6 元
            double fee = amount * 0.006;
            // 【历史补丁雷区】两年前临时塞进来的特殊规则：VIP 买超 500 元免手续费。
            // 这种补丁藏在巨型 if-else 里，改旁边渠道时一不小心就容易误删或改串
            if (vipUser && amount > 500) {
                fee = 0.0;
            }
            // 把这笔支付宝手续费记到账本里，再拼出纸质小票
            auditLogs.add("ALIPAY:" + orderId + ":fee=" + fee);
            receipt = "ALIPAY_PAID:" + orderId + ":payable=" + amount + ":fee=" + fee;
        } else if ("WECHAT".equals(normalized)) {
            // 微信支付同样按千分之六收手续费，没有 VIP 减免，单独记账并打小票
            double fee = amount * 0.006;
            auditLogs.add("WECHAT:" + orderId + ":fee=" + fee);
            receipt = "WECHAT_PAID:" + orderId + ":payable=" + amount + ":fee=" + fee;
        } else if ("UNIONPAY".equals(normalized)) {
            // 银联按千分之五（0.5%）收手续费，但 Math.min(..., 20.0) 表示“最多 20 元封顶”，再贵也不超过 20 块
            double fee = Math.min(amount * 0.005, 20.0);
            auditLogs.add("UNIONPAY:" + orderId + ":fee=" + fee);
            receipt = "UNIONPAY_PAID:" + orderId + ":payable=" + amount + ":fee=" + fee;
        } else if ("HUABEI".equals(normalized)) {
            // 花呗手续费高一些，按百分之一点二（1.2%）计算，同样记账、出小票
            double fee = amount * 0.012;
            auditLogs.add("HUABEI:" + orderId + ":fee=" + fee);
            receipt = "HUABEI_PAID:" + orderId + ":payable=" + amount + ":fee=" + fee;
        } else {
            // 走到这里说明不认识这个渠道：只要不拆开源码加新 else if，新渠道（如先用后付）就必定报错走不通
            throw new UnsupportedOperationException("不支持的支付方式，必须修改主类 if-else 分支: " + channel);
        }

        // 最后把“订单已变成已支付状态”补记到账本里，然后把小票交回给调用方
        auditLogs.add("ORDER_STATUS_UPDATED:" + orderId + ":PAID");
        return receipt;
    }

    // 对外查看账本：List.copyOf(...) 相当于给外面发一份“只读复印件”，防止别人拿到后乱涂改咱们的原件
    public List<String> getAuditLogs() {
        return List.copyOf(auditLogs);
    }
}
