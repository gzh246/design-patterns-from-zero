package com.designpatterns.fromzero.katas.kata04_checkout_chain.starter;

import java.util.List;

/**
 * 【第 4 关练手场 · 下单安检结果通知单】
 * 你好呀！当档案袋走完安检流水线后，就会生成我这张“体检报告”，清清楚楚告诉你到底通没通过、卡在了哪一关！
 *
 * @param approved      最终是否批准下单（true 全部过关，false 半路被拦下）
 * @param failedStep    卡住你的那一关名字（比如 "LOGIN" 或 "STOCK"；全部通过时为 null）
 * @param message       给顾客看的大白话结果提示（例如 "用户未登录" 或 "下单校验全部通过"）
 * @param executedSteps 这次实际路过并盖过章的关卡清单（用来检查有没有做到“一失败就立刻停下”）
 */
public record CheckoutResult(
        boolean approved,
        String failedStep,
        String message,
        List<String> executedSteps
) {
}
