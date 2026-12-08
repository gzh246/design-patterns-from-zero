package com.designpatterns.fromzero.katas.acceptance;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KatasBlackBoxAcceptanceTest {

    // ---------- Shared black-box contract abstractions across starter & reference ----------

    interface PaymentGatewayContract {
        record Receipt(String orderId, String channel, double paidAmount, double fee, String status) {}
        Receipt checkout(String channel, String orderId, double amount, boolean vip);
        void registerDigitalRmb();
        List<String> supportedChannels();
    }

    interface CouponCheckoutContract {
        record Summary(double payableAmount, double remainingBalance) {}
        Summary checkoutWithInflationCoupon(double initialBalance, double faceValue, double multiplier, double orderAmount);
        Summary checkoutWithFixedCoupon(double initialBalance, double discount, double orderAmount);
    }

    interface OrderBuilderContract {
        record BuiltOrder(String orderId, boolean giftWrap, boolean priorityDelivery, long payableCents) {}
        BuiltOrder build(String orderId, String userId, String skuId, int quantity, long unitPriceCents,
                         long discountCents, String address, boolean giftWrap, boolean priorityDelivery);
    }

    interface CheckoutChainContract {
        record Outcome(boolean approved, String failedStep, List<String> executedSteps) {}
        Outcome submit(String userId, boolean loggedIn, String address, String skuId,
                       int quantity, int stock, int limit, int riskScore);
        void registerCustomAntiScalperHandler();
    }

    interface OrderLifecycleContract {
        String status();
        void pay();
        void ship();
        void confirmDelivery();
        void cancel();
    }

    // ---------- Kata 01: Payment Strategy ----------

    @Test
    void kata01_referencePassesSharedContractWhileStarterHasHardcodedBranchAndNegativeAmountDefects() {
        PaymentGatewayContract reference = wrapKata01Reference();
        verifyKata01Baseline(reference);

        reference.registerDigitalRmb();
        assertTrue(reference.supportedChannels().contains("DIGITAL_RMB"));
        PaymentGatewayContract.Receipt rmb = reference.checkout("digital_rmb", "ORD-K1", 200.0, false);
        assertEquals("DIGITAL_RMB", rmb.channel());
        assertEquals(200.0, rmb.paidAmount(), 0.001);
        assertThrows(IllegalArgumentException.class,
                () -> reference.checkout("UNIONPAY", "ORD-K1-BAD", -50.0, false));

        PaymentGatewayContract starter = wrapKata01Starter();
        verifyKata01Baseline(starter);
        starter.registerDigitalRmb();
        assertFalse(starter.supportedChannels().contains("DIGITAL_RMB"));
        assertThrows(UnsupportedOperationException.class,
                () -> starter.checkout("DIGITAL_RMB", "ORD-K1-S", 200.0, false));
        // 缺陷：Starter 的 UNIONPAY 分支允许负金额直接支付成功
        PaymentGatewayContract.Receipt negativePaid = starter.checkout("UNIONPAY", "ORD-K1-NEG", -50.0, false);
        assertEquals(-50.0, negativePaid.paidAmount(), 0.001);
    }

    private static void verifyKata01Baseline(PaymentGatewayContract contract) {
        PaymentGatewayContract.Receipt alipay = contract.checkout("ALIPAY", "ORD-BASE", 1000.0, false);
        assertEquals(6.0, alipay.fee(), 0.001);
        assertEquals("PAID", alipay.status());
    }

    // ---------- Kata 02: Liskov Coupon ----------

    @Test
    void kata02_referenceEnforcesLspClampWhileStarterInflatesWalletBalance() {
        CouponCheckoutContract reference = wrapKata02Reference();
        CouponCheckoutContract.Summary fixedRef = reference.checkoutWithFixedCoupon(100.0, 10.0, 30.0);
        assertEquals(20.0, fixedRef.payableAmount(), 0.001);
        assertEquals(80.0, fixedRef.remainingBalance(), 0.001);

        CouponCheckoutContract.Summary inflationRef = reference.checkoutWithInflationCoupon(100.0, 25.0, 2.0, 30.0);
        assertEquals(0.0, inflationRef.payableAmount(), 0.001);
        assertEquals(100.0, inflationRef.remainingBalance(), 0.001);

        CouponCheckoutContract starter = wrapKata02Starter();
        CouponCheckoutContract.Summary inflationStarter = starter.checkoutWithInflationCoupon(100.0, 25.0, 2.0, 30.0);
        assertEquals(-20.0, inflationStarter.payableAmount(), 0.001);
        assertEquals(120.0, inflationStarter.remainingBalance(), 0.001);
    }

    // ---------- Kata 03: Order Builder ----------

    @Test
    void kata03_referenceMapsBooleansAndValidatesInvariantsWhileStarterSwapsAndAcceptsInvalidInput() {
        OrderBuilderContract reference = wrapKata03Reference();
        OrderBuilderContract.BuiltOrder valid = reference.build(
                "ORD-3", "U-1", "SKU-1", 2, 1000, 300, "上海市", true, false);
        assertTrue(valid.giftWrap());
        assertFalse(valid.priorityDelivery());
        assertEquals(1700L, valid.payableCents());

        assertThrows(IllegalArgumentException.class, () -> reference.build(
                "ORD-3", "U-1", "SKU-1", 1, 1000, 2000, "上海市", true, false));
        assertThrows(IllegalArgumentException.class, () -> reference.build(
                "ORD-3", "U-1", "SKU-1", 1, 1000, 0, "  ", true, false));

        OrderBuilderContract starter = wrapKata03Starter();
        OrderBuilderContract.BuiltOrder broken = starter.build(
                "ORD-3", "U-1", "SKU-1", 1, 1000, 2000, "", true, false);
        assertFalse(broken.giftWrap());
        assertTrue(broken.priorityDelivery());
        assertEquals(-1000L, broken.payableCents());
    }

    // ---------- Kata 04: Checkout Chain ----------

    @Test
    void kata04_referenceShortCircuitsAndExtendsWhileStarterRunsAllAndIgnoresCustomHandler() {
        CheckoutChainContract reference = wrapKata04Reference();
        assertTrue(reference.submit("U-1", true, "北京", "SKU-1", 1, 10, 5, 10).approved());

        CheckoutChainContract.Outcome refShortCircuit = reference.submit("", false, "", "SKU-1", 5, 0, 1, 95);
        assertFalse(refShortCircuit.approved());
        assertEquals("LOGIN", refShortCircuit.failedStep());
        assertEquals(List.of("LOGIN"), refShortCircuit.executedSteps());

        reference.registerCustomAntiScalperHandler();
        CheckoutChainContract.Outcome scalperBlocked = reference.submit("SCALPER-99", true, "北京", "SKU-1", 1, 10, 5, 10);
        assertFalse(scalperBlocked.approved());
        assertEquals("ANTI_SCALPER", scalperBlocked.failedStep());

        CheckoutChainContract starter = wrapKata04Starter();
        CheckoutChainContract.Outcome starterNoShortCircuit = starter.submit("", false, "", "SKU-1", 5, 0, 1, 95);
        assertFalse(starterNoShortCircuit.approved());
        assertEquals("RISK", starterNoShortCircuit.failedStep());
        assertEquals(List.of("LOGIN", "ADDRESS", "STOCK", "LIMIT", "RISK"), starterNoShortCircuit.executedSteps());

        starter.registerCustomAntiScalperHandler();
        assertTrue(starter.submit("SCALPER-99", true, "北京", "SKU-1", 1, 10, 5, 10).approved());
    }

    // ---------- Kata 05: Order State ----------

    @Test
    void kata05_referenceRejectsIllegalTransitionsWhileStarterAllowsUnpaidShipAndCancelledPay() {
        OrderLifecycleContract ref = wrapKata05Reference("ORD-K5-R");
        assertEquals("UNPAID", ref.status());
        assertThrows(IllegalStateException.class, ref::ship);
        assertThrows(IllegalStateException.class, ref::confirmDelivery);
        ref.pay();
        assertEquals("PAID", ref.status());
        ref.ship();
        assertEquals("SHIPPED", ref.status());
        assertThrows(IllegalStateException.class, ref::cancel);
        ref.confirmDelivery();
        assertEquals("COMPLETED", ref.status());

        OrderLifecycleContract starter = wrapKata05Starter("ORD-K5-S");
        starter.ship();
        assertEquals("SHIPPED", starter.status());
        starter.cancel();
        assertEquals("CANCELLED", starter.status());
        starter.pay();
        assertEquals("PAID", starter.status());
    }

    // ---------- Adapter helpers binding identical contracts to reference and starter ----------

    private static PaymentGatewayContract wrapKata01Reference() {
        var service = new com.designpatterns.fromzero.katas.kata01_payment_strategy.reference.PaymentService();
        return new PaymentGatewayContract() {
            @Override
            public Receipt checkout(String channel, String orderId, double amount, boolean vip) {
                var r = service.checkout(
                        new com.designpatterns.fromzero.katas.kata01_payment_strategy.reference.PaymentRequest(
                                channel, orderId, amount, vip));
                return new Receipt(r.orderId(), r.channel(), r.paidAmount(), r.fee(), r.status());
            }

            @Override
            public void registerDigitalRmb() {
                service.registerStrategy(new com.designpatterns.fromzero.katas.kata01_payment_strategy.reference.PaymentStrategy() {
                    @Override
                    public String channelCode() {
                        return "DIGITAL_RMB";
                    }

                    @Override
                    public com.designpatterns.fromzero.katas.kata01_payment_strategy.reference.PaymentReceipt pay(
                            com.designpatterns.fromzero.katas.kata01_payment_strategy.reference.PaymentRequest request) {
                        return new com.designpatterns.fromzero.katas.kata01_payment_strategy.reference.PaymentReceipt(
                                request.orderId(), "DIGITAL_RMB", request.amount(), 0.0, "PAID");
                    }
                });
            }

            @Override
            public List<String> supportedChannels() {
                return service.supportedChannels();
            }
        };
    }

    private static PaymentGatewayContract wrapKata01Starter() {
        var service = new com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentService();
        return new PaymentGatewayContract() {
            @Override
            public Receipt checkout(String channel, String orderId, double amount, boolean vip) {
                var r = service.checkout(
                        new com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentRequest(
                                channel, orderId, amount, vip));
                return new Receipt(r.orderId(), r.channel(), r.paidAmount(), r.fee(), r.status());
            }

            @Override
            public void registerDigitalRmb() {
                service.registerStrategy(new com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentStrategy() {
                    @Override
                    public String channelCode() {
                        return "DIGITAL_RMB";
                    }

                    @Override
                    public com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentReceipt pay(
                            com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentRequest request) {
                        return new com.designpatterns.fromzero.katas.kata01_payment_strategy.starter.PaymentReceipt(
                                request.orderId(), "DIGITAL_RMB", request.amount(), 0.0, "PAID");
                    }
                });
            }

            @Override
            public List<String> supportedChannels() {
                return service.supportedChannels();
            }
        };
    }

    private static CouponCheckoutContract wrapKata02Reference() {
        var svc = new com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.CouponCheckoutService();
        return new CouponCheckoutContract() {
            @Override
            public Summary checkoutWithInflationCoupon(double initialBalance, double faceValue, double multiplier, double orderAmount) {
                var wallet = new com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.UserWallet(initialBalance);
                var coupon = new com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.InflationCoupon(faceValue, multiplier);
                var s = svc.checkout(wallet, coupon, orderAmount);
                return new Summary(s.payableAmount(), s.remainingBalance());
            }

            @Override
            public Summary checkoutWithFixedCoupon(double initialBalance, double discount, double orderAmount) {
                var wallet = new com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.UserWallet(initialBalance);
                var coupon = new com.designpatterns.fromzero.katas.kata02_liskov_coupon.reference.FixedAmountCoupon(discount);
                var s = svc.checkout(wallet, coupon, orderAmount);
                return new Summary(s.payableAmount(), s.remainingBalance());
            }
        };
    }

    private static CouponCheckoutContract wrapKata02Starter() {
        var svc = new com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.CouponCheckoutService();
        return new CouponCheckoutContract() {
            @Override
            public Summary checkoutWithInflationCoupon(double initialBalance, double faceValue, double multiplier, double orderAmount) {
                var wallet = new com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.UserWallet(initialBalance);
                var coupon = new com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.InflationCoupon(faceValue, multiplier);
                var s = svc.checkout(wallet, coupon, orderAmount);
                return new Summary(s.payableAmount(), s.remainingBalance());
            }

            @Override
            public Summary checkoutWithFixedCoupon(double initialBalance, double discount, double orderAmount) {
                var wallet = new com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.UserWallet(initialBalance);
                var coupon = new com.designpatterns.fromzero.katas.kata02_liskov_coupon.starter.FixedAmountCoupon(discount);
                var s = svc.checkout(wallet, coupon, orderAmount);
                return new Summary(s.payableAmount(), s.remainingBalance());
            }
        };
    }

    private static OrderBuilderContract wrapKata03Reference() {
        return (orderId, userId, skuId, quantity, unitPriceCents, discountCents, address, giftWrap, priorityDelivery) -> {
            var order = com.designpatterns.fromzero.katas.kata03_order_builder.reference.Order.builder()
                    .orderId(orderId)
                    .userId(userId)
                    .skuId(skuId)
                    .quantity(quantity)
                    .unitPriceCents(unitPriceCents)
                    .discountCents(discountCents)
                    .shippingAddress(address)
                    .giftWrap(giftWrap)
                    .priorityDelivery(priorityDelivery)
                    .build();
            return new OrderBuilderContract.BuiltOrder(
                    order.getOrderId(), order.isGiftWrap(), order.isPriorityDelivery(), order.calculatePayableCents());
        };
    }

    private static OrderBuilderContract wrapKata03Starter() {
        return (orderId, userId, skuId, quantity, unitPriceCents, discountCents, address, giftWrap, priorityDelivery) -> {
            var order = com.designpatterns.fromzero.katas.kata03_order_builder.starter.Order.builder()
                    .orderId(orderId)
                    .userId(userId)
                    .skuId(skuId)
                    .quantity(quantity)
                    .unitPriceCents(unitPriceCents)
                    .discountCents(discountCents)
                    .shippingAddress(address)
                    .giftWrap(giftWrap)
                    .priorityDelivery(priorityDelivery)
                    .build();
            return new OrderBuilderContract.BuiltOrder(
                    order.getOrderId(), order.isGiftWrap(), order.isPriorityDelivery(), order.calculatePayableCents());
        };
    }

    private static CheckoutChainContract wrapKata04Reference() {
        var service = new com.designpatterns.fromzero.katas.kata04_checkout_chain.reference.CheckoutService();
        return new CheckoutChainContract() {
            @Override
            public Outcome submit(String userId, boolean loggedIn, String address, String skuId,
                                  int quantity, int stock, int limit, int riskScore) {
                var r = service.submit(new com.designpatterns.fromzero.katas.kata04_checkout_chain.reference.CheckoutRequest(
                        userId, loggedIn, address, skuId, quantity, stock, limit, riskScore));
                return new Outcome(r.approved(), r.failedStep(), r.executedSteps());
            }

            @Override
            public void registerCustomAntiScalperHandler() {
                service.addHandler(new com.designpatterns.fromzero.katas.kata04_checkout_chain.reference.CheckoutHandler() {
                    @Override
                    public String stepName() {
                        return "ANTI_SCALPER";
                    }

                    @Override
                    protected String validate(
                            com.designpatterns.fromzero.katas.kata04_checkout_chain.reference.CheckoutRequest request) {
                        return "SCALPER-99".equals(request.userId()) ? "命中黄牛黑名单" : null;
                    }
                });
            }
        };
    }

    private static CheckoutChainContract wrapKata04Starter() {
        var service = new com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutService();
        return new CheckoutChainContract() {
            @Override
            public Outcome submit(String userId, boolean loggedIn, String address, String skuId,
                                  int quantity, int stock, int limit, int riskScore) {
                var r = service.submit(new com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutRequest(
                        userId, loggedIn, address, skuId, quantity, stock, limit, riskScore));
                return new Outcome(r.approved(), r.failedStep(), r.executedSteps());
            }

            @Override
            public void registerCustomAntiScalperHandler() {
                service.addHandler(new com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutHandler() {
                    @Override
                    public String stepName() {
                        return "ANTI_SCALPER";
                    }

                    @Override
                    protected String validate(
                            com.designpatterns.fromzero.katas.kata04_checkout_chain.starter.CheckoutRequest request) {
                        return "SCALPER-99".equals(request.userId()) ? "命中黄牛黑名单" : null;
                    }
                });
            }
        };
    }

    private static OrderLifecycleContract wrapKata05Reference(String orderId) {
        var ctx = new com.designpatterns.fromzero.katas.kata05_order_state.reference.OrderContext(orderId);
        return new OrderLifecycleContract() {
            @Override
            public String status() {
                return ctx.getStatus();
            }

            @Override
            public void pay() {
                ctx.pay();
            }

            @Override
            public void ship() {
                ctx.ship();
            }

            @Override
            public void confirmDelivery() {
                ctx.confirmDelivery();
            }

            @Override
            public void cancel() {
                ctx.cancel();
            }
        };
    }

    private static OrderLifecycleContract wrapKata05Starter(String orderId) {
        var ctx = new com.designpatterns.fromzero.katas.kata05_order_state.starter.OrderContext(orderId);
        return new OrderLifecycleContract() {
            @Override
            public String status() {
                return ctx.getStatus();
            }

            @Override
            public void pay() {
                ctx.pay();
            }

            @Override
            public void ship() {
                ctx.ship();
            }

            @Override
            public void confirmDelivery() {
                ctx.confirmDelivery();
            }

            @Override
            public void cancel() {
                ctx.cancel();
            }
        };
    }
}
