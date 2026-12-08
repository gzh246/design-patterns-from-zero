package com.designpatterns.fromzero.modern21.acceptance;

import com.designpatterns.fromzero.modern21.modern_record_builder.classic.ClassicCouponRule;
import com.designpatterns.fromzero.modern21.modern_record_builder.modern.ModernCouponRule;
import com.designpatterns.fromzero.modern21.modern_strategy_template.boundary.ColdChainShippingStrategy;
import com.designpatterns.fromzero.modern21.modern_strategy_template.boundary.GiantLambdaIncident;
import com.designpatterns.fromzero.modern21.modern_strategy_template.classic.ClassicAlipayOrderFlow;
import com.designpatterns.fromzero.modern21.modern_strategy_template.classic.ClassicExpressShipping;
import com.designpatterns.fromzero.modern21.modern_strategy_template.classic.ClassicNormalShipping;
import com.designpatterns.fromzero.modern21.modern_strategy_template.classic.ClassicSameCityShipping;
import com.designpatterns.fromzero.modern21.modern_strategy_template.modern.ModernOrderFlow;
import com.designpatterns.fromzero.modern21.modern_strategy_template.modern.ModernShippingStrategies;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic.ClassicPhysical;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic.ClassicPriceVisitor;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic.ClassicService;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic.ClassicShippingVisitor;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic.ClassicVirtual;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern.Physical;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern.Product;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern.ProductOperations;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern.Service;
import com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern.Virtual;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModernJava21BlackBoxAcceptanceTest {

    @Test
    void modernStrategyAndTemplate_matchClassicBehaviorAndExposeLambdaStackBoundary() {
        ModernShippingStrategies modern = new ModernShippingStrategies();
        assertEquals(new ClassicNormalShipping().calculate(2.0, 5.0), modern.calculate("normal", 2.0, 5.0), 0.001);
        assertEquals(new ClassicExpressShipping().calculate(2.0, 5.0), modern.calculate("express", 2.0, 5.0), 0.001);
        assertEquals(new ClassicSameCityShipping().calculate(2.0, 5.0), modern.calculate("sameCity", 2.0, 5.0), 0.001);
        assertThrows(IllegalArgumentException.class, () -> modern.calculate("unknown", 2.0, 5.0));

        ModernOrderFlow modernFlow = new ModernOrderFlow();
        List<String> classicSteps = new ClassicAlipayOrderFlow().execute("ORD-21-A");
        List<String> modernSteps = modernFlow.executeOrderFlow("ORD-21-A", ctx -> ctx.add("PAY_ALIPAY:" + ctx.orderId()));
        assertEquals(classicSteps, modernSteps);

        GiantLambdaIncident.ColdChainOrder boundaryOkOrder =
                new GiantLambdaIncident.ColdChainOrder("ORD-COLD-OK", 2.0, 10.0, -18.0, false);
        assertEquals(new ColdChainShippingStrategy().calculate(boundaryOkOrder),
                new GiantLambdaIncident().process("coldChain", boundaryOkOrder), 0.001);

        GiantLambdaIncident.ColdChainOrder badColdOrder =
                new GiantLambdaIncident.ColdChainOrder("ORD-COLD", 2.0, 10.0, -20.0, false);
        IllegalStateException lambdaEx = assertThrows(IllegalStateException.class,
                () -> new GiantLambdaIncident().process("coldChain", badColdOrder));
        assertTrue(Arrays.stream(lambdaEx.getStackTrace()).anyMatch(f -> f.getMethodName().startsWith("lambda$")));

        IllegalStateException namedEx = assertThrows(IllegalStateException.class,
                () -> new ColdChainShippingStrategy().calculate(badColdOrder));
        assertTrue(Arrays.stream(namedEx.getStackTrace())
                .anyMatch(f -> f.getClassName().endsWith("ColdChainShippingStrategy")
                        && f.getMethodName().equals("applyTemperatureSurcharge")));
    }

    @Test
    void modernVisitorSealed_usesSealedHierarchyAndExhaustivePatternMatchingSwitch() {
        assertTrue(Product.class.isSealed());
        Set<Class<?>> permitted = Arrays.stream(Product.class.getPermittedSubclasses()).collect(Collectors.toSet());
        assertEquals(Set.of(Physical.class, Virtual.class, Service.class), permitted);

        // 也验证运行时本地 exhaustive switch（不带 default）能直接覆盖 sealed permits
        List<Product> products = List.of(
                new Physical("SKU-P", 100.0, 4.0),
                new Virtual("SKU-V", 59.0),
                new Service("SKU-S", 120.0, 2)
        );
        for (Product product : products) {
            String kind = switch (product) {
                case Physical(var sku, var price, var weight) -> "P:" + sku;
                case Virtual(var sku, var price) -> "V:" + sku;
                case Service(var sku, var rate, var hrs) -> "S:" + sku;
            };
            assertTrue(kind.contains("SKU-"));
        }

        ClassicPriceVisitor priceVisitor = new ClassicPriceVisitor();
        ClassicShippingVisitor shippingVisitor = new ClassicShippingVisitor();
        assertEquals(new ClassicPhysical("SKU-P", 100.0, 4.0).accept(priceVisitor),
                ProductOperations.calcPrice(products.get(0)), 0.001);
        assertEquals(new ClassicVirtual("SKU-V", 59.0).accept(priceVisitor),
                ProductOperations.calcPrice(products.get(1)), 0.001);
        assertEquals(new ClassicService("SKU-S", 120.0, 2).accept(priceVisitor),
                ProductOperations.calcPrice(products.get(2)), 0.001);
        assertEquals(new ClassicPhysical("SKU-P", 100.0, 4.0).accept(shippingVisitor),
                ProductOperations.calcShipping(products.get(0)), 0.001);
        assertEquals(0.0, ProductOperations.calcShipping(products.get(1)), 0.001);
        assertEquals(0.0, ProductOperations.calcShipping(products.get(2)), 0.001);
    }

    @Test
    void modernRecordBuilder_normalizesAndValidatesInvariantsInCompactConstructor() {
        ClassicCouponRule classic = ClassicCouponRule.builder()
                .couponCode("VIP50")
                .minOrderAmount(200.0)
                .discountAmount(50.0)
                .stackable(true)
                .build();

        ModernCouponRule modern = new ModernCouponRule("  VIP50 ", 200.0, 50.0, true);
        assertEquals(classic.getCouponCode(), modern.couponCode());
        assertEquals(classic.getMinOrderAmount(), modern.minOrderAmount(), 0.001);
        assertEquals(classic.getDiscountAmount(), modern.discountAmount(), 0.001);
        assertEquals(classic.isStackable(), modern.stackable());

        assertThrows(IllegalArgumentException.class, () -> new ModernCouponRule(null, 100.0, 10.0, false));
        assertThrows(IllegalArgumentException.class, () -> new ModernCouponRule(" ", 100.0, 10.0, false));
        assertThrows(IllegalArgumentException.class, () -> new ModernCouponRule("BAD", 10.0, 20.0, false));
        assertThrows(IllegalArgumentException.class, () -> new ModernCouponRule("BAD", 100.0, -5.0, false));
    }
}
