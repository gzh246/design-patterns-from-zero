package com.designpatterns.fromzero.labs.acceptance;

import com.designpatterns.fromzero.labs.lab01_strategy_vs_state.state.OrderContext;
import com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy.ExpressShipping;
import com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy.NormalShipping;
import com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy.SameCityShipping;
import com.designpatterns.fromzero.labs.lab01_strategy_vs_state.strategy.ShippingCalculator;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.Shipping;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.adapter.ShippingAdapter;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.adapter.ThirdPartyLogisticsSdk;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.decorator.InsuranceShippingDecorator;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.decorator.SmsShippingDecorator;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.decorator.StandardShipping;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.facade.FulfillmentFacade;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.facade.InventorySubsystem;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.facade.WarehouseSubsystem;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.proxy.ShippingProxy;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.PostPayTaskState;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.chain.ChainHandlers;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.chain.PostPayHandler;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.observer.ObserverTaskImplementations;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.observer.PostPayEventBus;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.pipeline.PaymentPipeline;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.pipeline.SettlementContext;
import com.designpatterns.fromzero.labs.lab03_constraint_architectures.saga.PaymentSagaOrchestrator;
import com.designpatterns.fromzero.labs.lab04_overengineering.overengineered.OverengineeredConfigService;
import com.designpatterns.fromzero.labs.lab04_overengineering.simple.SimpleConfigParser;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SynthesisLabsBlackBoxAcceptanceTest {

    @Test
    void lab01StrategyVsState_contrastsExternalSwapWithInternalLifecycle() {
        ShippingCalculator calc = new ShippingCalculator(new NormalShipping());
        assertEquals(6.0, calc.calculateFee(3.0, 10.0), 0.001);
        calc.setStrategy(new ExpressShipping());
        assertEquals(21.0, calc.calculateFee(3.0, 10.0), 0.001);
        calc.setStrategy(new SameCityShipping());
        assertEquals(30.0, calc.calculateFee(3.0, 10.0), 0.001);

        OrderContext order = new OrderContext("ORD-LAB01");
        assertEquals("UNPAID", order.currentStateName());
        assertThrows(IllegalStateException.class, order::ship);
        order.pay();
        assertEquals("PAID", order.currentStateName());
        assertThrows(IllegalStateException.class, order::pay);
        order.ship();
        order.confirmReceipt();
        assertEquals("COMPLETED", order.currentStateName());
    }

    @Test
    void lab02FourWrappers_distinguishesAndComposesAdapterDecoratorProxyFacade() {
        Shipping adapted = new ShippingAdapter(new ThirdPartyLogisticsSdk());
        assertEquals("3P[ORD-1->CD,2000g]", adapted.ship("ORD-1", "CD", 2.0));

        Shipping decorated = new InsuranceShippingDecorator(new SmsShippingDecorator(new StandardShipping()));
        assertEquals("SHIP[ORD-2->CD,2.0kg]+SMS_NOTIFY+INSURED", decorated.ship("ORD-2", "CD", 2.0));

        ShippingProxy proxy = new ShippingProxy(decorated, Set.of("ops"), "guest");
        assertThrows(SecurityException.class, () -> proxy.ship("ORD-3", "CD", 1.0));
        proxy.setCurrentOperator("ops");
        assertTrue(proxy.ship("ORD-3", "CD", 1.0).endsWith("+INSURED"));

        FulfillmentFacade facade = new FulfillmentFacade(
                new InventorySubsystem(), new WarehouseSubsystem(), proxy);
        String out = facade.shipOrder("ORD-4", "SKU-1", 1, "SH", 1.5);
        assertEquals("SHIP[ORD-4->SH,1.5kg]+SMS_NOTIFY+INSURED", out);
    }

    @Test
    void lab03ConstraintArchitectures_divergesAcrossObserverChainPipelineAndSaga() {
        // 1. Observer: 异步独立执行，扣库存失败不影响发通知、加积分和审计
        PostPayEventBus bus = new PostPayEventBus();
        bus.subscribe(ObserverTaskImplementations.inventoryObserver());
        bus.subscribe(ObserverTaskImplementations.notificationObserver());
        bus.subscribe(ObserverTaskImplementations.pointsObserver());
        bus.subscribe(ObserverTaskImplementations.auditObserver());
        PostPayTaskState obsState = new PostPayTaskState("ORD-OBS-1", 100.0, 5, 2, 0);
        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            bus.publishAsync(obsState, pool).join();
        } finally {
            pool.shutdown();
        }
        assertEquals(1, bus.getFailures().size());
        assertEquals(100, obsState.getPoints());
        assertEquals(List.of("PAY_OK:ORD-OBS-1"), obsState.getNotifications());
        assertEquals(List.of("AUDIT:ORD-OBS-1"), obsState.getAuditLogs());

        // 2. Chain: 库存不足即刻短路，后续通知/积分/日志全部不触发
        PostPayHandler chain = ChainHandlers.stockHandler();
        chain.linkWith(ChainHandlers.notificationHandler())
                .linkWith(ChainHandlers.pointsHandler())
                .linkWith(ChainHandlers.auditHandler());
        PostPayTaskState chainState = new PostPayTaskState("ORD-CHN-1", 100.0, 5, 2, 0);
        PostPayHandler.ChainOutcome outcome = chain.handle(chainState);
        assertFalse(outcome.completed());
        assertEquals("STOCK_INSUFFICIENT", outcome.abortedReason());
        assertEquals(0, chainState.getPoints());
        assertTrue(chainState.getNotifications().isEmpty());

        // 3. Pipeline: 必须全步走完且后步消费前步加工结果
        PostPayTaskState pipState = new PostPayTaskState("ORD-PIP-1", 300.0, 1, 10, 0);
        SettlementContext pipOut = PaymentPipeline.defaultPostPayPipeline()
                .execute(new SettlementContext(pipState, 50.0));
        assertEquals(250.0, pipOut.getActualPaidAmount(), 0.001);
        assertEquals(250, pipOut.getPointsEarned());
        assertEquals(250, pipState.getPoints());
        assertEquals(9, pipState.getStock());

        // 4. Saga: 记账失败时对已完成步骤逆序补偿
        PostPayTaskState sagaState = new PostPayTaskState("ORD-SAG-1", 180.0, 3, 20, 40);
        sagaState.setFailAudit(true);
        PaymentSagaOrchestrator.SagaResult sagaResult = PaymentSagaOrchestrator.defaultPostPaySaga().run(sagaState);
        assertFalse(sagaResult.succeeded());
        assertEquals(List.of("STOCK", "POINTS", "NOTIFICATION"), sagaResult.executedSteps());
        assertEquals(List.of("NOTIFICATION", "POINTS", "STOCK"), sagaResult.compensatedSteps());
        assertEquals(20, sagaState.getStock());
        assertEquals(40, sagaState.getPoints());
        assertEquals(List.of("PAY_OK:ORD-SAG-1", "PAY_ROLLBACK:ORD-SAG-1"), sagaState.getNotifications());
    }

    @Test
    void lab04Overengineering_simpleAndOverengineeredReturnSameParsedConfig() {
        String json = "{\"timeout\":\"5000\",\"retry\":\"3\"}";
        String xml = "<config><timeout>5000</timeout><retry>3</retry></config>";

        SimpleConfigParser simple = new SimpleConfigParser();
        OverengineeredConfigService complex = new OverengineeredConfigService();

        assertEquals(Map.of("timeout", "5000", "retry", "3"), simple.parse("JSON", json));
        assertEquals(simple.parse("JSON", json), complex.parseConfig("JSON", json));
        assertEquals(simple.parse("XML", xml), complex.parseConfig("XML", xml));
    }
}
