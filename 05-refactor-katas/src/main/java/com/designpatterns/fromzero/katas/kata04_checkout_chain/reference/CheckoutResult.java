package com.designpatterns.fromzero.katas.kata04_checkout_chain.reference;

import java.util.List;

/**
 * 【第 4 关参考答案 · 下单安检结果通知单】
 * 不管是半路被拦下（短路）还是全部闯关成功，最后都会由责任链打包出我这张只读报告单。
 *
 * @param approved      是否放行下单（true 全部通过，false 被某关挡回）
 * @param failedStep    拦下你的那一关名字（通过时为 null）
 * @param message       给调用方和用户看的原因说明
 * @param executedSteps 这次实际执行过的关卡记录（只读列表，用来验证有没有做到“首错即停”）
 */
public record CheckoutResult(
        boolean approved,
        String failedStep,
        String message,
        List<String> executedSteps
) {
}
