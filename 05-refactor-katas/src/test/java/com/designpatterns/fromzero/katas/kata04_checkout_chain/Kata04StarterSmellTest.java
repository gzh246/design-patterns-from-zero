package com.designpatterns.fromzero.katas.kata04_checkout_chain;

import com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutHandler;
import com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutRequest;
import com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutResult;
import com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【第 4 关 · 案发现场取证本（坏味道复现测试）】
 * 默认 mvn test 会通过本测试——用来留存重构前的两大现场罪证：
 * 1）游客根本没登录，老代码却不短路，傻傻跑完 5 道关还把失败原因覆盖成了“风控拦截”；
 * 2）运营紧急派来“反黄牛安检员”排队，结果老代码直接把人无视，大黄牛照样畅通无阻买走了货！
 */
class Kata04StarterSmellTest {

    @Test
    void baselineHappyPathWorksInStarter() {
        // 故事 1（乖顾客正常下单）：已登录、填了杭州地址、买 1 件（库存 10、限购 5）、风险分 20 -> 老代码能放行
        CheckoutService service = new CheckoutService();
        CheckoutResult result = service.submit(
                new CheckoutRequest("USR-10", true, "杭州", "SKU-1", 1, 10, 5, 20));
        // 验证：正常好人下单确实是 approved = true
        assertTrue(result.approved());
    }

    @Test
    void reproducesNoShortCircuitAndIgnoredCustomHandlerSmell() {
        CheckoutService service = new CheckoutService();

        // 故事 2（不短路的乌龙）：派一个“全身都是毛病”的请求——没登录、没地址、库存为 0、超限购、风险分 95！
        // 按理说第 1 关 LOGIN 就该当场拦下，可老代码一路跑完 5 关，还把 failedStep 覆盖成了最后的 "RISK"！
        CheckoutResult result = service.submit(
                new CheckoutRequest("", false, "", "SKU-1", 5, 0, 1, 95));
        // 虽然最终结果确实是没批准（false）……
        assertFalse(result.approved());
        // 罪证 1：真正卡壳的是 LOGIN，结果报错却变成了 RISK，而且白跑了全部 5 关！
        assertEquals("RISK", result.failedStep());
        // 罪证 2：印章列表居然满满当当盖了 5 枚，证明完全没有短路！
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK", "LIMIT", "RISK"), result.executedSteps());

        // 故事 3（反黄牛保安被晾在一边）：双十一大促紧急追加第 6 关“反黄牛黑名单 ANTI_SCALPER”
        service.addHandler(new CheckoutHandler() {
            @Override
            public String stepName() {
                // 新安检员报上大名
                return "ANTI_SCALPER";
            }

            @Override
            protected String validate(CheckoutRequest request) {
                // 只要走到这一关就拦截黄牛，返回中文拦截理由
                return "命中黄牛黑名单";
            }
        });
        // 罪证 2：黑名单大黄牛 "SCALPER-99" 来下单，因为 addHandler 是空实现，他竟然大摇大摆下单成功了！
        CheckoutResult scalperResult = service.submit(
                new CheckoutRequest("SCALPER-99", true, "广州", "SKU-1", 1, 10, 5, 10));
        // 实锤：approved 居然是 true，反黄牛规则彻底失效！
        assertTrue(scalperResult.approved());
    }
}
