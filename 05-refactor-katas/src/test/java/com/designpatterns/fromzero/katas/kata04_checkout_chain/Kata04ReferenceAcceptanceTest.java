package com.designpatterns.fromzero.katas.kata04_checkout_chain;

import com.designpatterns.fromzero.katas.kata04_checkout_chain.reference.CheckoutHandler;
import com.designpatterns.fromzero.katas.kata04_checkout_chain.reference.CheckoutRequest;
import com.designpatterns.fromzero.katas.kata04_checkout_chain.reference.CheckoutResult;
import com.designpatterns.fromzero.katas.kata04_checkout_chain.reference.CheckoutService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【第 4 关 · 参考答案体检单（验收 reference/）】
 * 用三幕电商安检故事，验证参考答案里的 5 关责任链能做到“顺序放行、首错即停、随手外挂第 6 关”全部满分！
 * 顺便看懂小断言：assertNull 检查是不是没有失败步骤，List.of(...) 用来核对走过的关卡名单顺序！
 */
class Kata04ReferenceAcceptanceTest {

    @Test
    void approvesValidCheckoutAcrossAllFiveSteps() {
        // 故事 1（正常好顾客丝滑通关）：已登录、填北京地址、买 2 件（仓库库存 10、限购 5）、风控 20 分（安全）
        CheckoutService service = new CheckoutService();
        CheckoutRequest request = new CheckoutRequest(
                "USR-10", true, "北京市朝阳区1号", "SKU-1", 2, 10, 5, 20);

        // 把档案袋交给安检总台，从排头一路走到队尾
        CheckoutResult result = service.submit(request);

        // 验收 1：最终放行（approved == true），没有任何失败步骤（failedStep == null）
        assertTrue(result.approved());
        assertNull(result.failedStep());
        // 验收 2：通关卡上严格按 LOGIN -> ADDRESS -> STOCK -> LIMIT -> RISK 盖齐 5 枚印章
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK", "LIMIT", "RISK"), result.executedSteps());
    }

    @Test
    void shortCircuitsImmediatelyOnFirstFailedStep() {
        // 故事 2（精准短路不浪费）：分别在第 1、3、5 关制造故障，检验责任链是否每次都立刻踩刹车！
        CheckoutService service = new CheckoutService();

        // 剧本 A（游客乱闯）：没登录还缺地址缺库存高风险 -> 第 1 关 LOGIN 当场刹停！
        CheckoutResult unauthenticated = service.submit(
                new CheckoutRequest("", false, "", "SKU-1", 5, 0, 1, 95));
        // 核对拦截结果：未批准下单，且明确指出第一处翻车点是 LOGIN
        assertFalse(unauthenticated.approved());
        assertEquals("LOGIN", unauthenticated.failedStep());
        // 关键短路证明：印章列表里只有 ["LOGIN"]，后面 4 关连门都没碰！
        assertEquals(List.of("LOGIN"), unauthenticated.executedSteps());

        // 剧本 B（买太多没货了）：登录和地址没毛病，但买 5 件而现货仅 2 件 -> 第 3 关 STOCK 当场刹停！
        CheckoutResult outOfStock = service.submit(
                new CheckoutRequest("USR-10", true, "上海", "SKU-1", 5, 2, 1, 95));
        // 核对拦截结果：未批准下单，精准指出卡在 STOCK（库存不足）
        assertFalse(outOfStock.approved());
        assertEquals("STOCK", outOfStock.failedStep());
        // 关键短路证明：只走了前 3 关，绝不浪费算力去查限购 LIMIT 和风控 RISK！
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK"), outOfStock.executedSteps());

        // 剧本 C（疑似黑客/机器刷单）：前 4 关都过，但风险分 90 分踩中风控红线（>= 80） -> 第 5 关 RISK 拦下
        CheckoutResult highRisk = service.submit(
                new CheckoutRequest("USR-10", true, "上海", "SKU-1", 1, 10, 5, 90));
        // 确认未通过、卡在 RISK 关，且印章记录走完了全部 5 步
        assertFalse(highRisk.approved());
        assertEquals("RISK", highRisk.failedStep());
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK", "LIMIT", "RISK"), highRisk.executedSteps());

        // 剧本 D（两手空空传 null）：入口大门直接抛 IllegalArgumentException 拦截
        assertThrows(IllegalArgumentException.class, () -> service.submit(null));
    }

    @Test
    void supportsAppendingCustomHandlerWithoutModifyingCoreChain() {
        // 故事 3（零改动加挂反黄牛保安）：现场追加第 6 关 ANTI_SCALPER，测试拦黄牛 + 放好人两条路线！
        // 这就是责任链模式的爽感：加新规则只需往队尾接一节车厢，不用拆原有代码！
        CheckoutService service = new CheckoutService();
        // 不改 CheckoutService 源码，直接用 addHandler 把新保安排到队尾
        service.addHandler(new CheckoutHandler() {
            @Override
            public String stepName() {
                // 新安检员的关卡名牌
                return "ANTI_SCALPER";
            }

            @Override
            protected String validate(CheckoutRequest request) {
                // 识别黑名单账号 "SCALPER-99" 就拦截，普通顾客返回 null 放行
                if ("SCALPER-99".equals(request.userId())) {
                    return "命中黄牛黑名单";
                }
                return null;
            }
        });

        // 路线 1（抓黄牛）："SCALPER-99" 过完前 5 关，在第 6 关 ANTI_SCALPER 被当场拿下！
        CheckoutResult blocked = service.submit(
                new CheckoutRequest("SCALPER-99", true, "广州", "SKU-1", 1, 10, 5, 10));
        // 确认被拦截、失败关名是 ANTI_SCALPER、共盖 6 枚印章
        assertFalse(blocked.approved());
        assertEquals("ANTI_SCALPER", blocked.failedStep());
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK", "LIMIT", "RISK", "ANTI_SCALPER"), blocked.executedSteps());

        // 路线 2（放好人）：普通顾客 "NORMAL-1" 顺利走完全部 6 关，下单获批！
        CheckoutResult passed = service.submit(
                new CheckoutRequest("NORMAL-1", true, "广州", "SKU-1", 1, 10, 5, 10));
        // 确认放行，并且同样盖齐 6 枚印章（证明新保安确实参与了审核并亮了绿灯）
        assertTrue(passed.approved());
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK", "LIMIT", "RISK", "ANTI_SCALPER"), passed.executedSteps());
    }
}
