package com.designpatterns.fromzero.behavioral.p18_chain;

import com.designpatterns.fromzero.behavioral.p18_chain.after.AddressHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.after.LimitHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.after.LoginHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.after.OrderHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.after.OrderRequest;
import com.designpatterns.fromzero.behavioral.p18_chain.after.OrderResult;
import com.designpatterns.fromzero.behavioral.p18_chain.after.RiskHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.after.StockHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.before.MonolithicOrderSubmitter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【小实验场】用两场对比实验，亲眼看看“责任链（游乐园 5 道可拼装安检门）”有多好用！
 *
 * 实验 1：旧的“水泥浇死安检通道”想插一道实名认证门？门都没有，直接报错；
 * 实验 2：新的“积木式安检门”既能半路当场拦人省力气，又能随时换顺序、加新门、撤旧门！
 */
class ChainOfResponsibilityTest {

    /** 实验 1：验证改造前的“一体式下单方法”焊死了关卡，无法插入新安检门。 */
    @Test
    void before_monolithicSubmitterCannotInsertOrReorderGates() {
        // 第 1 步：请出改造前把 5 道检查死死焊在同一方法里的旧下单器
        MonolithicOrderSubmitter submitter = new MonolithicOrderSubmitter();

        // 第 2 步：试一笔库存不够的单（已登录、有地址、库存 1 件但要买 2 件、限购 5、无风险、不查实名）
        MonolithicOrderSubmitter.SubmitOutcome stockFail =
                submitter.submitOrder(true, true, 1, 2, 5, false, false);
        // 旧方法虽然能拦下“商品库存不足”……
        assertFalse(stockFail.success());
        assertEquals("商品库存不足", stockFail.message());

        // 第 3 步：……但只要想新插一道“实名认证门”（最后一个参数传 true），不改源码立刻抛异常罢工！
        assertThrows(UnsupportedOperationException.class,
                () -> submitter.submitOrder(true, true, 10, 1, 2, false, true));
    }

    /** 实验 2：验证乐高式责任链的三大超能力——逐关传递、半路拦截短路、热插拔重排加新门！ */
    @Test
    void after_chainShortCircuitsSupportsReorderingAndExtension() {
        // 第 1 步：像拼乐高一样，把 5 道独立安检门按标准顺序排好队（登录 → 地址 → 库存 → 限购 → 风控）
        OrderHandler standardChain = OrderHandler.link(
                new LoginHandler(),
                new AddressHandler(),
                new StockHandler(),
                new LimitHandler(),
                new RiskHandler()
        );

        // 第 2 步（场景 1：守规矩的好游客）
        // 填表参数依次是：用户 U100、已登录、有地址、库存 10、买 2 件、限购 2 件、无风险、已实名
        OrderRequest validReq = new OrderRequest("U100", true, true, 10, 2, 2, false, true);
        OrderResult okResult = standardChain.handle(validReq);
        // 全部条件合格：成功拿票，正式订单号是 ORD-U100
        assertTrue(okResult.success());
        assertEquals("ORD-U100", okResult.orderId());
        // 检查背面印章足迹：5 道门一个没落，最后盖上了 CREATE_ORDER 正式建单章！
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK", "LIMIT", "RISK", "CREATE_ORDER"),
                okResult.executedSteps());

        // 第 3 步（场景 2：半路被拦下——短路省力演示）
        // 填表参数：用户 U101、已登录、有地址、仓库只剩 1 件却想买 2 件（库存不够！）
        OrderRequest outOfStock = new OrderRequest("U101", true, true, 1, 2, 2, false, true);
        OrderResult failResult = standardChain.handle(outOfStock);
        // 走到第 3 道“库存门”就当场被拦下开红条，订单号为空（null）
        assertFalse(failResult.success());
        assertEquals("商品库存不足", failResult.message());
        assertNull(failResult.orderId());
        // 看盖章足迹：只查到 STOCK 就立刻停住了，后面的 LIMIT、RISK、CREATE_ORDER 压根没费力去查！
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK"), failResult.executedSteps());

        // 第 4 步（场景 3：热插拔换顺序 + 加新门）：老安检门源码一行不改，当场现造一道“实名认证门”
        OrderHandler realNameHandler = new OrderHandler() {
            @Override
            public OrderResult handle(OrderRequest request) {
                // 盖上 "REAL_NAME" 印章
                request.recordStep("REAL_NAME");
                if (!request.isRealNameVerified()) {
                    // 没做实名认证？当场拦截开红条！
                    return OrderResult.fail("请先完成实名认证", request.getTrace());
                }
                // 实名通过，把游客递给下一道安检门
                return handleNext(request);
            }
        };

        // 重新拼出一条“秒杀专属安检通道”：把风控门提到第 1 位，插进实名门，同时撤掉限购门！
        OrderHandler seckillChain = OrderHandler.link(
                new RiskHandler(),      // 抢购最怕黄牛，把风控保安挪到第 1 位站岗
                new LoginHandler(),     // 第 2 位：查登录
                realNameHandler,        // 第 3 位：把刚造好的“实名认证新门”直接插进队伍中间
                new AddressHandler(),   // 第 4 位：查地址
                new StockHandler()      // 第 5 位：查库存（这次秒杀链不查限购，直接省掉 LimitHandler）
        );

        // 第 5 步：放一个高风险黄牛进来测试（倒数第 2 个参数 highRisk = true）
        OrderRequest riskyReq = new OrderRequest("U102", true, true, 10, 5, 2, true, false);
        OrderResult riskBlocked = seckillChain.handle(riskyReq);
        // 刚踏进第 1 道风控门就被秒拦，后面 4 道门连看都没看（足迹只有 RISK）！
        assertFalse(riskBlocked.success());
        assertEquals("交易存在风险", riskBlocked.message());
        assertEquals(List.of("RISK"), riskBlocked.executedSteps());

        // 第 6 步：放一个无风险但未实名的游客（最后一个参数 realNameVerified = false）
        OrderRequest unverifiedReq = new OrderRequest("U103", true, true, 10, 5, 2, false, false);
        OrderResult realNameBlocked = seckillChain.handle(unverifiedReq);
        // 顺利通过了风控门和登录门，正好被我们新插进来的第 3 道“实名门”稳稳拦住！
        assertFalse(realNameBlocked.success());
        assertEquals("请先完成实名认证", realNameBlocked.message());
        assertEquals(List.of("RISK", "LOGIN", "REAL_NAME"), realNameBlocked.executedSteps());
    }
}
