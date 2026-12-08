package com.designpatterns.fromzero.principles.p01_opening.after;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【改良后的标准收银台】把“永远不变的结账步骤”固定下来，把“会变的渠道规则”外包出去。
 * 无论今天只有支付宝，还是明年加了十种新渠道，结账的 5 步大流程都一成不变：
 * 查验订单 -> 找出对应渠道 -> 让渠道自己扣款 -> 记回调账 -> 更新订单状态。
 */
public class PaymentProcessor {

    // 渠道通讯录（Map 就像一本按名字查人的小本本）：输入渠道名，立刻翻出对应的收款插件；再也不用写长长的 if-else！
    private final Map<String, PaymentMethod> methods = new HashMap<>();
    // 流水账本（List 按先后顺序记账）；加了 final 贴封条，保证账本引用不会被整个替换掉
    private final List<String> auditLogs = new ArrayList<>();

    // 构造方法：开店初始化时，把老板先准备好的一批支付渠道逐个登记进通讯录
    public PaymentProcessor(List<PaymentMethod> initialMethods) {
        // 用增强 for 循环把每个渠道插件依次拿出来，统一走下面的 register 方法做登记（顺便把名字整理规范）
        for (PaymentMethod method : initialMethods) {
            register(method);
        }
    }

    // 登记新渠道的“插槽入口”：新来的支付方式随时调用这个方法插进来就行，收银台源码一行不用改！
    public void register(PaymentMethod method) {
        // 把渠道名去掉前后空格（trim）、全转成大写（toUpperCase）再存进通讯录，防止有人写小写 "alipay" 导致找不到
        methods.put(method.channelCode().trim().toUpperCase(), method);
    }

    // 【核心骨架方法】这里给方法加上 final（贴了封条），意思是不准子类胡乱重写这 5 步的先后顺序！
    // 唯一会变化的只有第 3 步“怎么扣款算手续费”，交给查出来的那个渠道自己去做（这就是多态的威力）
    public final PaymentReceipt pay(PaymentRequest request) {
        // 第 1 步：先检查付款卡片上的订单号和金额合不合法，不合法直接拦在门外
        validate(request);
        // 第 2 步：按卡片上写的渠道名字，去通讯录里翻出对应的支付工具
        PaymentMethod method = resolveMethod(request.channel());
        // 第 3 步：让这个支付工具自己去算手续费并扣款（收银台完全不用操心它内部怎么算）
        double fee = method.executePay(request);
        // 第 4 步：收到扣款结果后，往流水账本里记一笔回调记录
        onCallback(method.channelCode(), request.orderId(), fee);
        // 第 5 步：把订单状态标记成已支付（"PAID"）
        updateOrderStatus(request.orderId(), "PAID");
        // 最后把结果打包成一张塑封只读小票（PaymentReceipt）交回给调用方
        return new PaymentReceipt(method.channelCode(), request.orderId(), request.amount(), fee, "PAID");
    }

    // 内部安检员：如果整个付款单是空的、没填订单号、订单号全是空格、或者金额不大于 0，马上亮红灯报错
    private void validate(PaymentRequest request) {
        if (request == null || request.orderId() == null || request.orderId().isBlank() || request.amount() <= 0) {
            // 抛出“非法参数异常”，把有问题的订单直接拦死在第一步，避免脏数据继续往下流
            throw new IllegalArgumentException("订单号或金额不合法");
        }
    }

    // 内部查表员：根据渠道名称去 Map 通讯录里找人
    private PaymentMethod resolveMethod(String channel) {
        // 连渠道名字都没写（null），当然没法付款，直接告诉调用方不能留空
        if (channel == null) {
            throw new UnsupportedOperationException("支付方式不能为空");
        }
        // 把名字去空格转大写后去通讯录里按名字查找对应的支付插件
        PaymentMethod method = methods.get(channel.trim().toUpperCase());
        // 如果查出来是 null（通讯录里没这个人），说明这个渠道还没登记，果断报错提醒
        if (method == null) {
            throw new UnsupportedOperationException("未注册的支付方式: " + channel);
        }
        // 顺利找到了！把这个支付插件交回给主流程去执行扣款
        return method;
    }

    // 内部记账动作 1：记录“哪个渠道、哪笔订单、扣了多少手续费”
    private void onCallback(String channelCode, String orderId, double fee) {
        auditLogs.add(channelCode + ":" + orderId + ":fee=" + fee);
    }

    // 内部记账动作 2：记录“这笔订单的状态已经更新成了 PAID”
    private void updateOrderStatus(String orderId, String status) {
        auditLogs.add("ORDER_STATUS_UPDATED:" + orderId + ":" + status);
    }

    // 对外提供账本查询：用 List.copyOf(...) 发一份“只读复印件”，外人只能看、不能篡改咱们里面的原件
    public List<String> getAuditLogs() {
        return List.copyOf(auditLogs);
    }
}
