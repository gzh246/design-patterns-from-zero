package com.designpatterns.fromzero.behavioral.p16_template_method.after;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 【角色自我介绍】我是“爸爸写好的做蛋糕总配方”（模板方法抽象父类）。
 * 爸爸把 6 步主流程用 final pay() 贴封条固定下来，公共检查和风控统一只写一份；
 * 中间“放什么口味果酱”（abstract doPay()）留给子类填空，最后再留一个可选的“撒糖霜”空位！
 */
public abstract class AbstractPayService {

    /**
     * 贴了封条的总流程（秘密武器是 final 关键字：禁止任何子类改写或打乱顺序！）。
     *
     * 不管支付宝、微信还是花呗，都必须按这 6+1 步一步步走，谁也休想跳过安全风控。
     * 爸爸按固定节拍喊到哪一步，孩子才出来填自己的空位，绝不会乱套。
     */
    public final List<String> pay(String orderId, double amount) {
        // 先检查订单号不能是空的，防止带着空单子白忙活
        Objects.requireNonNull(orderId, "orderId must not be null");
        List<String> steps = new ArrayList<>();
        validate(orderId, amount, steps);          // 第 1 步（爸爸管）：检查金额是不是大于 0
        createPayOrder(orderId, steps);            // 第 2 步（爸爸管）：登记一张支付单
        riskCheck(orderId, amount, steps);         // 第 3 步（爸爸管）：全员必过的安全风控大门！
        steps.add(doPay(orderId, amount));         // 第 4 步（孩子填空）：各自放不同口味的果酱（真正扣款）
        handleCallback(orderId, steps);            // 第 5 步（爸爸管）：收下扣款成功的回执
        updateStatus(orderId, steps);              // 第 6 步（爸爸管）：把订单标记成“已支付”
        afterPayHook(orderId, steps);              // 第 7 步（可选撒糖霜）：默认啥也不做，需要的孩子再加料
        // 返回只读清单，防止外人拿到记录后偷偷涂改走过的步骤
        return Collections.unmodifiableList(steps);
    }

    /** 公共第 1 步：检查付款金额必须大于 0 元（private 表示孩子不许乱动这一步）。 */
    private void validate(String orderId, double amount, List<String> steps) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive: " + amount);
        }
        steps.add("VALIDATE:" + orderId);
    }

    /** 公共第 2 步：给这笔订单建一张支付流水单。 */
    private void createPayOrder(String orderId, List<String> steps) {
        steps.add("CREATE_PAY_ORDER:" + orderId);
    }

    /** 公共第 3 步：安全风控大门，单笔超过 50,000 元直接拦下，所有渠道都自动受保护！ */
    private void riskCheck(String orderId, double amount, List<String> steps) {
        if (amount > 50_000) {
            throw new IllegalStateException("Risk check blocked excessive amount: " + amount);
        }
        steps.add("RISK_CHECK:" + orderId);
    }

    /** 公共第 5 步：统一处理支付渠道发回来的成功回执。 */
    private void handleCallback(String orderId, List<String> steps) {
        steps.add("HANDLE_CALLBACK:" + orderId);
    }

    /** 公共第 6 步：统一把订单状态改成“已支付”。 */
    private void updateStatus(String orderId, List<String> steps) {
        steps.add("UPDATE_STATUS_PAID:" + orderId);
    }

    /**
     * 留给孩子的必填空位（抽象方法：就像蛋糕里“放什么口味果酱”）。
     * 父类只管留空位，支付宝、微信、花呗各自填上自己专属的扣款动作就行。
     */
    protected abstract String doPay(String orderId, double amount);

    /**
     * 可选的“要不要撒糖霜”扩展空位：默认什么都不做，支付宝、微信不用理它；
     * 只有像花呗这样付完钱还要多干一件事（生成分期账单）的子类，才自己补写这里。
     */
    protected void afterPayHook(String orderId, List<String> steps) {
        // 默认不撒糖霜，什么都不做
    }
}
