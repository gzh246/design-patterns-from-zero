package com.designpatterns.fromzero.katas.kata04_checkout_chain.starter;

import java.util.List;

/**
 * 【第 4 关练手场 · 已经帮你造好的“安检员标准工牌”（抽象父类）】
 * 你好呀！题目已经很贴心地把“责任链”的骨架模板提前造好放在这里啦！
 * 每位安检员就像游乐园排队检票的工作人员，彼此手拉手记住自己身后的下一位（next）：
 * 你只要继承我，把每道校验拆成独立的小安检员，再在 CheckoutService 里把他们串成一串就能通关！
 */
public abstract class CheckoutHandler {

    // 指向排在我身后的下一位安检员（如果我是队尾最后一人，这里就是 null）
    private CheckoutHandler next;

    // 把下一位安检员牵到我身后，并返回下一位，方便像火车车厢一样一节节接下去
    public CheckoutHandler setNext(CheckoutHandler next) {
        this.next = next;
        return next;
    }

    public CheckoutHandler getNext() {
        return next;
    }

    // TODO [给你的小线索]: 每个具体安检员子类都要报出自己这关的名字，比如 "LOGIN"、"ADDRESS"、"STOCK"、"LIMIT"、"RISK"。
    public abstract String stepName();

    /**
     * 只负责检查“自己这一关”的规矩：通过就返回 null，不通过就返回中文失败原因。
     */
    // TODO [给你的小线索]: 每个子类只要把原来 CheckoutService 里对应那一小段 if 搬到这里就行，特别清爽！
    protected abstract String validate(CheckoutRequest request);

    // 核心秘密武器（final 锁死的短路流程骨架）：
    // 1. 先在本关打卡；2. 查本关，不通过立刻当场“短路”回家；3. 通过且后面还有人，就递给 next 继续查！
    public final CheckoutResult handle(CheckoutRequest request, List<String> executedSteps) {
        executedSteps.add(stepName());
        String error = validate(request);
        if (error != null) {
            return new CheckoutResult(false, stepName(), error, List.copyOf(executedSteps));
        }
        if (next != null) {
            return next.handle(request, executedSteps);
        }
        return new CheckoutResult(true, null, "下单校验全部通过", List.copyOf(executedSteps));
    }
}
