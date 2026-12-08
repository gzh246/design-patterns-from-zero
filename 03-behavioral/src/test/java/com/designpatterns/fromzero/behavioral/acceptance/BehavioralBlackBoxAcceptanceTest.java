package com.designpatterns.fromzero.behavioral.acceptance;

import com.designpatterns.fromzero.behavioral.p15_strategy.after.ExpressShipping;
import com.designpatterns.fromzero.behavioral.p15_strategy.after.NormalShipping;
import com.designpatterns.fromzero.behavioral.p15_strategy.after.ShippingCalculator;
import com.designpatterns.fromzero.behavioral.p15_strategy.after.ShippingStrategy;
import com.designpatterns.fromzero.behavioral.p15_strategy.after.ShippingStrategyRegistry;
import com.designpatterns.fromzero.behavioral.p15_strategy.before.MonolithicShippingCalculator;
import com.designpatterns.fromzero.behavioral.p16_template_method.after.AbstractPayService;
import com.designpatterns.fromzero.behavioral.p16_template_method.after.HuabeiService;
import com.designpatterns.fromzero.behavioral.p16_template_method.before.DuplicatedHuabeiService;
import com.designpatterns.fromzero.behavioral.p17_observer.after.InventoryObserver;
import com.designpatterns.fromzero.behavioral.p17_observer.after.NotifyObserver;
import com.designpatterns.fromzero.behavioral.p17_observer.after.Order;
import com.designpatterns.fromzero.behavioral.p17_observer.after.OrderEventBus;
import com.designpatterns.fromzero.behavioral.p17_observer.after.OrderObserver;
import com.designpatterns.fromzero.behavioral.p17_observer.before.MonolithicOrder;
import com.designpatterns.fromzero.behavioral.p18_chain.after.AddressHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.after.LimitHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.after.LoginHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.after.OrderHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.after.OrderRequest;
import com.designpatterns.fromzero.behavioral.p18_chain.after.OrderResult;
import com.designpatterns.fromzero.behavioral.p18_chain.after.RiskHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.after.StockHandler;
import com.designpatterns.fromzero.behavioral.p18_chain.before.MonolithicOrderSubmitter;
import com.designpatterns.fromzero.behavioral.p19_command.after.CommandInvoker;
import com.designpatterns.fromzero.behavioral.p19_command.after.ProductPriceService;
import com.designpatterns.fromzero.behavioral.p19_command.after.UpdatePriceCommand;
import com.designpatterns.fromzero.behavioral.p19_command.before.DirectProductPriceService;
import com.designpatterns.fromzero.behavioral.p20_state.after.OrderContext;
import com.designpatterns.fromzero.behavioral.p20_state.before.StringStatusOrder;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.ArrayProductCatalog;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.CatalogCollection;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.CategoryNode;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.CategoryTreeCatalog;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.ListProductCatalog;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.Product;
import com.designpatterns.fromzero.behavioral.p22_iterator.after.ProductReportService;
import com.designpatterns.fromzero.behavioral.p22_iterator.before.LegacyProductReport;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.AddressComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.CouponComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.OrderPageMediator;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.PointsComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.PriceComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.ShippingComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.after.SubmitButtonComponent;
import com.designpatterns.fromzero.behavioral.p23_mediator.before.TangledCheckoutPage;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.PhysicalProduct;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.PriceVisitor;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.ProductVisitor;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.ServiceProduct;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.ShippingVisitor;
import com.designpatterns.fromzero.behavioral.p24_visitor.after.VirtualProduct;
import com.designpatterns.fromzero.behavioral.p24_visitor.before.NaiveProductOperationService;
import com.designpatterns.fromzero.behavioral.p25_memento.after.ActivityConfig;
import com.designpatterns.fromzero.behavioral.p25_memento.after.ConfigHistory;
import com.designpatterns.fromzero.behavioral.p25_memento.after.ConfigMemento;
import com.designpatterns.fromzero.behavioral.p25_memento.before.MutableActivityConfig;
import com.designpatterns.fromzero.behavioral.p29_interpreter.after.Expression;
import com.designpatterns.fromzero.behavioral.p29_interpreter.after.RuleContext;
import com.designpatterns.fromzero.behavioral.p29_interpreter.after.RuleParser;
import com.designpatterns.fromzero.behavioral.p29_interpreter.before.NaiveRuleEvaluator;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BehavioralBlackBoxAcceptanceTest {

    @Test
    void p15Strategy_swapsAlgorithmsAndRegistersNewTypeWithoutEditingCore() {
        MonolithicShippingCalculator legacy = new MonolithicShippingCalculator();
        assertThrows(UnsupportedOperationException.class, () -> legacy.calcShippingFee("coldChain", 2.0, 5.0));

        ShippingCalculator calculator = new ShippingCalculator(new NormalShipping());
        assertEquals(4.0, calculator.calc(2.0, 10.0), 0.001);
        calculator.setStrategy(new ExpressShipping());
        assertEquals(19.0, calculator.calc(2.0, 10.0), 0.001);

        ShippingStrategyRegistry registry = new ShippingStrategyRegistry();
        registry.register(new ShippingStrategy() {
            @Override
            public String type() {
                return "coldChain";
            }

            @Override
            public double calc(double weightKg, double distanceKm) {
                return weightKg * 5.0 + distanceKm * 0.5;
            }
        });
        assertEquals(15.0, registry.calcByType("coldChain", 2.0, 10.0), 0.001);
    }

    @Test
    void p16TemplateMethod_enforcesRiskCheckAcrossAllSubclasses() {
        assertFalse(new DuplicatedHuabeiService().pay("ORD-1", 100.0).contains("RISK_CHECK:ORD-1"));

        AbstractPayService huabei = new HuabeiService();
        List<String> steps = huabei.pay("ORD-2", 100.0);
        assertTrue(steps.contains("RISK_CHECK:ORD-2"));
        assertTrue(steps.contains("HOOK_HUABEI_INSTALLMENT_BILL:ORD-2"));
        assertThrows(IllegalStateException.class, () -> huabei.pay("ORD-3", 99_999.0));
    }

    @Test
    void p17Observer_broadcastsAndUnsubscribesDynamically() {
        MonolithicOrder legacy = new MonolithicOrder("ORD-1");
        assertThrows(UnsupportedOperationException.class, () -> legacy.paySuccess("AUDIT"));

        List<String> trace = new ArrayList<>();
        OrderEventBus bus = new OrderEventBus();
        OrderObserver inventory = new InventoryObserver(trace);
        OrderObserver notify = new NotifyObserver(trace);
        OrderObserver audit = event -> trace.add("AUDIT:" + event.orderId());
        bus.subscribe(inventory);
        bus.subscribe(notify);
        bus.subscribe(audit);

        new Order("ORD-10", "U-1", 100.0, bus).paySuccess();
        assertEquals(3, trace.size());
        assertTrue(trace.contains("AUDIT:ORD-10"));

        trace.clear();
        assertTrue(bus.unsubscribe(audit));
        new Order("ORD-11", "U-1", 100.0, bus).paySuccess();
        assertEquals(2, trace.size());
        assertFalse(trace.stream().anyMatch(s -> s.startsWith("AUDIT:")));
    }

    @Test
    void p18Chain_shortCircuitsAndSupportsDynamicReordering() {
        MonolithicOrderSubmitter legacy = new MonolithicOrderSubmitter();
        assertThrows(UnsupportedOperationException.class,
                () -> legacy.submitOrder(true, true, 10, 1, 2, false, true));

        OrderHandler standard = OrderHandler.link(
                new LoginHandler(), new AddressHandler(), new StockHandler(), new LimitHandler(), new RiskHandler());
        OrderResult stockFailed = standard.handle(new OrderRequest("U-1", true, true, 1, 2, 5, false, true));
        assertFalse(stockFailed.success());
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK"), stockFailed.executedSteps());

        OrderHandler reordered = OrderHandler.link(
                new RiskHandler(), new LoginHandler(), new AddressHandler(), new StockHandler());
        OrderResult riskBlocked = reordered.handle(new OrderRequest("U-2", true, true, 10, 1, 5, true, true));
        assertFalse(riskBlocked.success());
        assertEquals(List.of("RISK"), riskBlocked.executedSteps());
    }

    @Test
    void p19Command_undoesBulkPriceMistake99To9Point9() {
        DirectProductPriceService legacy = new DirectProductPriceService();
        legacy.initPrice("SKU-A", 99.0);
        legacy.updatePrice(List.of("SKU-A"), 9.9);
        assertFalse(legacy.supportsUndo());

        ProductPriceService priceService = new ProductPriceService();
        priceService.initPrice("SKU-A", 99.0);
        priceService.initPrice("SKU-B", 199.0);

        CommandInvoker invoker = new CommandInvoker();
        invoker.execute(new UpdatePriceCommand(priceService, List.of("SKU-A", "SKU-B"), 9.9));
        assertEquals(9.9, priceService.getPrice("SKU-A"));
        assertTrue(invoker.undoLast());
        assertEquals(99.0, priceService.getPrice("SKU-A"));
        assertEquals(199.0, priceService.getPrice("SKU-B"));
    }

    @Test
    void p20State_blocksIllegalTransitionsAndTypoBugs() {
        StringStatusOrder legacy = new StringStatusOrder();
        legacy.ship();
        assertEquals("已发货", legacy.getState());

        OrderContext order = new OrderContext();
        assertEquals("UNPAID", order.getStateName());
        assertThrows(IllegalStateException.class, order::ship);
        assertEquals("UNPAID", order.getStateName());

        order.pay();
        assertEquals("PAID", order.getStateName());
        assertThrows(IllegalStateException.class, order::pay);

        order.ship();
        assertEquals("SHIPPED", order.getStateName());
        assertThrows(IllegalStateException.class, order::cancel);
        assertThrows(IllegalStateException.class, order::ship);
    }

    @Test
    void p22Iterator_unifiesArrayListAndNestedCategoryTree() {
        LegacyProductReport.LegacyProduct[] legacyArr = {
                new LegacyProductReport.LegacyProduct("A1", "A1", true)
        };
        List<LegacyProductReport.LegacyProduct> legacyList = List.of(
                new LegacyProductReport.LegacyProduct("L1", "L1", true)
        );
        LegacyProductReport.LegacyCategory legacyRoot = new LegacyProductReport.LegacyCategory("Root");
        LegacyProductReport.LegacyCategory legacySub = new LegacyProductReport.LegacyCategory("Sub");
        legacySub.addProduct(new LegacyProductReport.LegacyProduct("S1", "S1", true));
        legacyRoot.addSubCategory(legacySub);
        // Before 漏掉递归子分类
        assertEquals(2, new LegacyProductReport().countInStock(legacyArr, legacyList, legacyRoot));

        Product[] arrayData = {new Product("A1", "A1", true, 10.0), new Product("A2", "A2", false, 10.0)};
        List<Product> listData = List.of(new Product("L1", "L1", true, 20.0));
        CategoryNode root = new CategoryNode("Root");
        CategoryNode level1 = new CategoryNode("L1");
        CategoryNode level2 = new CategoryNode("L2");
        level1.addProduct(new Product("T1", "T1", true, 30.0));
        level2.addProduct(new Product("T2", "T2", true, 40.0));
        level2.addProduct(new Product("T3", "T3", false, 50.0));
        level1.addSubCategory(level2);
        root.addSubCategory(level1);

        CatalogCollection arrayCatalog = new ArrayProductCatalog(arrayData);
        CatalogCollection listCatalog = new ListProductCatalog(listData);
        CatalogCollection treeCatalog = new CategoryTreeCatalog(root);

        ProductReportService report = new ProductReportService();
        assertEquals(4, report.countInStock(List.of(arrayCatalog, listCatalog, treeCatalog)));
        assertEquals(3, report.collectAll(treeCatalog).size());

        Iterator<Product> it = treeCatalog.iterator();
        while (it.hasNext()) {
            it.next();
        }
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void p23Mediator_keepsPricePointsAndSubmitConsistent() {
        TangledCheckoutPage.PriceWidget legacyPrice = new TangledCheckoutPage.PriceWidget(100.0);
        TangledCheckoutPage.PointsWidget legacyPoints = new TangledCheckoutPage.PointsWidget();
        TangledCheckoutPage.SubmitButton legacySubmit = new TangledCheckoutPage.SubmitButton();
        TangledCheckoutPage.CouponWidget legacyCoupon = new TangledCheckoutPage.CouponWidget();
        legacyCoupon.wire(legacyPrice, legacyPoints, legacySubmit);
        legacyCoupon.selectCoupon(30.0);
        assertFalse(legacySubmit.isEnabled());

        CouponComponent coupon = new CouponComponent();
        AddressComponent address = new AddressComponent();
        ShippingComponent shipping = new ShippingComponent();
        PriceComponent price = new PriceComponent(100.0);
        PointsComponent points = new PointsComponent();
        SubmitButtonComponent submit = new SubmitButtonComponent();
        new OrderPageMediator(coupon, address, shipping, price, points, submit);

        assertFalse(submit.isEnabled());
        address.selectRegion("LOCAL");
        assertTrue(submit.isEnabled());
        coupon.selectCoupon(20.0);
        assertEquals(85.0, price.getPayable(), 0.001);
        assertEquals(85, points.getEarnablePoints());
    }

    @Test
    void p24Visitor_usesDoubleDispatchAndSupportsNewOperations() {
        NaiveProductOperationService legacy = new NaiveProductOperationService();
        assertEquals(0.0, legacy.calcPrice(new NaiveProductOperationService.ServiceItem("安装", 100.0, 2)));

        List<com.designpatterns.fromzero.behavioral.p24_visitor.after.Product> items = List.of(
                new PhysicalProduct("键盘", 200.0, 2.0),
                new VirtualProduct("会员", 100.0, 0.9),
                new ServiceProduct("安装", 60.0, 2)
        );
        PriceVisitor priceVisitor = new PriceVisitor();
        ShippingVisitor shippingVisitor = new ShippingVisitor();
        for (var p : items) {
            p.accept(priceVisitor);
            p.accept(shippingVisitor);
        }
        assertEquals(410.0, priceVisitor.getTotalPrice(), 0.001);
        assertEquals(10.0, shippingVisitor.getTotalShipping(), 0.001);

        List<String> skus = new ArrayList<>();
        ProductVisitor tagVisitor = new ProductVisitor() {
            @Override
            public void visit(PhysicalProduct p) {
                skus.add("P:" + p.getName());
            }

            @Override
            public void visit(VirtualProduct p) {
                skus.add("V:" + p.getName());
            }

            @Override
            public void visit(ServiceProduct p) {
                skus.add("S:" + p.getName());
            }
        };
        items.forEach(p -> p.accept(tagVisitor));
        assertEquals(List.of("P:键盘", "V:会员", "S:安装"), skus);
    }

    @Test
    void p25Memento_restoresSnapshotWithoutExposingInternalState() {
        MutableActivityConfig legacy = new MutableActivityConfig("GRID", List.of("A"), Map.of("k", "v"));
        legacy.updateLayoutAndFloors("BAD", List.of());
        assertFalse(legacy.supportsRollback());

        ActivityConfig config = new ActivityConfig("GRID", List.of("A", "B"), Map.of("rule1", "100-10"));
        ConfigHistory history = new ConfigHistory();
        history.push(config.save());

        config.updateLayoutAndFloors("SINGLE", List.of("C"));
        config.putRule("rule1", "BAD");
        assertEquals("SINGLE", config.getLayout());

        config.restore(history.pop());
        assertEquals("GRID", config.getLayout());
        assertEquals(List.of("A", "B"), config.getFloors());
        assertEquals(Map.of("rule1", "100-10"), config.getRules());
        assertThrows(IllegalStateException.class, history::pop);

        long publicMethods = Arrays.stream(ConfigMemento.class.getDeclaredMethods())
                .filter(m -> Modifier.isPublic(m.getModifiers()))
                .count();
        assertEquals(0L, publicMethods);
    }

    @Test
    void p29Interpreter_parsesAndEvaluatesNestedParenthesesAst() {
        String expr = "(age > 18 OR vip == true) AND spend >= 1000";
        NaiveRuleEvaluator legacy = new NaiveRuleEvaluator();
        assertThrows(IllegalArgumentException.class,
                () -> legacy.evaluate(expr, Map.of("age", 20, "vip", false, "spend", 1200)));

        Expression ast = new RuleParser().parse(expr);
        assertTrue(ast.interpret(new RuleContext(Map.of("age", 15, "vip", true, "spend", 1000))));
        assertFalse(ast.interpret(new RuleContext(Map.of("age", 25, "vip", true, "spend", 999))));
    }
}
