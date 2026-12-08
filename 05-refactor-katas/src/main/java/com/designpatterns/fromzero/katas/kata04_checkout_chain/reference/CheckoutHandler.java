package com.designpatterns.fromzero.katas.kata04_checkout_chain.reference;

import java.util.List;

/**
 * 【第 4 关参考答案 · 安检员抽象父类（责任链模式 + 模板方法模式双剑合璧）】
 * 为什么说这里的写法超级聪明？
 * 父类把“打卡记录 -> 检查本关 -> 不合格立刻短路回家 -> 合格才交下一位”这套流程用 final 死死焊牢，
 * 子类只要回答两个超简单的问题：“我叫啥名（stepName）”和“我这关查啥（validate）”。
 * 这样不管将来新增多少个风控安检员，都绝对不会有人忘写短路 return！
 */
public abstract class CheckoutHandler {

    // 指向队伍里紧跟在我身后的下一位安检员（队尾最后一人这里为 null）
    private CheckoutHandler next;

    // 牵起下一位安检员的手，并顺手把下一位返回，支持链式串联（a.setNext(b).setNext(c)）
    public CheckoutHandler setNext(CheckoutHandler next) {
        this.next = next;
        return next;
    }

    public CheckoutHandler getNext() {
        return next;
    }

    // 抽象方法 1：每个具体安检员自己报出关卡名字（例如 "LOGIN"、"STOCK"）
    public abstract String stepName();

    // 抽象方法 2：每个具体安检员只管自己的一亩三分地——合格返回 null，不合格返回错误提示
    protected abstract String validate(CheckoutRequest request);

    // 为什么这里必须加上 final？
    // 就像流水线的总开关，锁死不让子类乱改流程顺序！
    // 谁也不能绕开“打卡 -> 失败立刻短路 -> 成功才传给 next”的铁律！
    public final CheckoutResult handle(CheckoutRequest request, List<String> executedSteps) {
        // 第 1 步：在通关卡上盖下本关印章，证明确实查到了这一步
        executedSteps.add(stepName());
        // 第 2 步：调用具体子类的专属检查规则
        String error = validate(request);
        if (error != null) {
            // 第 3 步（核心短路！）：本关没过，立刻打包失败结果掉头回家，
            // 后面的所有安检员连见都不见，既省时间又不会把真正的失败原因给覆盖掉！
            return new CheckoutResult(false, stepName(), error, List.copyOf(executedSteps));
        }
        // 第 4 步：本关绿灯！如果身后还有下一位安检员，就把档案袋和通关卡接力递过去
        if (next != null) {
            return next.handle(request, executedSteps);
        }
        // 第 5 步：身后没人了，说明所有关卡全部通关！用 List.copyOf 封好只读记录并放行下单
        return new CheckoutResult(true, null, "下单校验全部通过", List.copyOf(executedSteps));
    }
}
