package com.designpatterns.fromzero.katas.kata04_checkout_chain;

import com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutHandler;
import com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutRequest;
import com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutResult;
import com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【第 4 关 · 你的通关考卷（验收 starter/，运行 mvn test -Pverify-starter 批改）】
 * 考你三大本领：1）正常顾客按顺序闯完 5 关；2）坏单在第一处毛病立刻“短路”停下；
 * 3）大促临时往队尾追加第 6 关“反黄牛安检员”后，立刻能精准抓黄牛并放行好人！
 */
class Kata04StarterAcceptanceTest {

    @Test
    void approvesValidCheckoutAcrossAllFiveSteps() {
        // 考题 1（好顾客畅通无阻）：顾客已登录、填好北京地址、买 2 件（库存 10、限购 5）、风控分 20（安全）。
        // 如果这里报红：检查你的 5 个安检员有没有按 LOGIN -> ADDRESS -> STOCK -> LIMIT -> RISK 顺序串进链里！
        CheckoutService service = new CheckoutService();
        CheckoutRequest request = new CheckoutRequest(
                "USR-10", true, "北京市朝阳区1号", "SKU-1", 2, 10, 5, 20);

        CheckoutResult result = service.submit(request);

        // 验收：必须批准通过、无失败步骤，且通关卡上整整齐齐盖满 5 枚印章
        assertTrue(result.approved());
        assertNull(result.failedStep());
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK", "LIMIT", "RISK"), result.executedSteps());
    }

    @Test
    void shortCircuitsImmediatelyOnFirstFailedStep() {
        // 考题 2（一失败立刻短路！）：测试在不同关卡翻车时，后面所有安检员都绝不能被吵醒！
        // 如果这里报红：说明你还没真正把执行委托给 CheckoutHandler.handle(...)，或者在某一步漏了短路。
        CheckoutService service = new CheckoutService();

        // 剧本 A：根本没登录（还同时缺地址、库存 0、风控 95） -> 必须在第 1 关 LOGIN 当场拦停，只留 1 枚印章！
        CheckoutResult unauthenticated = service.submit(
                new CheckoutRequest("", false, "", "SKU-1", 5, 0, 1, 95));
        // 核对：未获批，且失败步骤必须是第一个出错的 "LOGIN"（绝不能被后面的 "RISK" 覆盖！）
        assertFalse(unauthenticated.approved());
        assertEquals("LOGIN", unauthenticated.failedStep());
        // 如果这行报红并显示跑了 5 步，说明旧代码还没拆成责任链短路哦！
        assertEquals(List.of("LOGIN"), unauthenticated.executedSteps());

        // 剧本 B：登录和地址都对，但想买 5 件而仓库只有 2 件 -> 在第 3 关 STOCK 立刻停住，绝不进 LIMIT 和 RISK！
        CheckoutResult outOfStock = service.submit(
                new CheckoutRequest("USR-10", true, "上海", "SKU-1", 5, 2, 1, 95));
        // 核对：未获批，且明确停在第 3 关 "STOCK"
        assertFalse(outOfStock.approved());
        assertEquals("STOCK", outOfStock.failedStep());
        // 核对印章列表：只允许走过前 3 关，不能吵醒后面的限购和风控！
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK"), outOfStock.executedSteps());

        // 剧本 C：前 4 关都正常，但风险分高达 90 分（>= 80 触发风控） -> 走满 5 关并在 RISK 拦截
        CheckoutResult highRisk = service.submit(
                new CheckoutRequest("USR-10", true, "上海", "SKU-1", 1, 10, 5, 90));
        // 核对结果：被拒、失败关名是 RISK、且 5 关都按序盖过章
        assertFalse(highRisk.approved());
        assertEquals("RISK", highRisk.failedStep());
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK", "LIMIT", "RISK"), highRisk.executedSteps());

        // 剧本 D：传个 null 空气请求进来 -> 直接抛 IllegalArgumentException 拒绝
        assertThrows(IllegalArgumentException.class, () -> service.submit(null));
    }

    @Test
    void supportsAppendingCustomHandlerWithoutModifyingCoreChain() {
        // 考题 3（队尾动态插拔新安检员）：不改 CheckoutService，现场调 addHandler 追加第 6 关反黄牛保安！
        // 如果这里报红：检查你的 addHandler 有没有把新节点接到 tail 后面并更新 tail，且别忘了先清掉新节点的 next。
        CheckoutService service = new CheckoutService();
        // 用匿名子类现场造出第 6 关“反黄牛安检员”并挂到链尾
        service.addHandler(new CheckoutHandler() {
            @Override
            public String stepName() {
                // 第 6 关的专属名牌
                return "ANTI_SCALPER";
            }

            @Override
            protected String validate(CheckoutRequest request) {
                // 盯紧黑名单账号 "SCALPER-99"，发现就拦下，其他人放行（返回 null）
                if ("SCALPER-99".equals(request.userId())) {
                    return "命中黄牛黑名单";
                }
                return null;
            }
        });

        // 抓黄牛测试："SCALPER-99" 顺利混过前 5 关，但在第 6 关 ANTI_SCALPER 被一把抓住！
        CheckoutResult blocked = service.submit(
                new CheckoutRequest("SCALPER-99", true, "广州", "SKU-1", 1, 10, 5, 10));
        // 核对：确实拦住了、失败关是 ANTI_SCALPER、通关卡盖满 6 枚印章
        assertFalse(blocked.approved());
        assertEquals("ANTI_SCALPER", blocked.failedStep());
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK", "LIMIT", "RISK", "ANTI_SCALPER"), blocked.executedSteps());

        // 放行好人测试：普通顾客 "NORMAL-1" 稳稳走完全部 6 关并获批下单！
        CheckoutResult passed = service.submit(
                new CheckoutRequest("NORMAL-1", true, "广州", "SKU-1", 1, 10, 5, 10));
        // 核对：批准下单，且第 6 关反黄牛保安也确实盖了绿灯章
        assertTrue(passed.approved());
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK", "LIMIT", "RISK", "ANTI_SCALPER"), passed.executedSteps());
    }
}
