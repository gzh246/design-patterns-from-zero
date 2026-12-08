package com.designpatterns.fromzero.structural.p12_bridge.after;

import java.util.ArrayList;
import java.util.List;

/**
 * 【角色自我介绍 · 桥接重构版】嗨，我是“把大账单拆成好几期慢慢付的遥控器”——分期支付模式！
 * 以前每加一家渠道都要把“拆账公式”重抄一遍；现在拆账逻辑只写在我这一个类里，
 * 拆完每一期多少钱，直接顺着桥（channel）反复按“扣款键”就行，清清爽爽！
 */
public class InstallmentPayment extends Payment {
    // 一共要分成几期来还（默认 3 期，也可以自己传 6 期、12 期）
    private final int periods;

    // 懒人快捷构造：不写期数时，默认帮顾客分成 3 期
    public InstallmentPayment(PayChannel channel) {
        this(channel, 3);
    }

    // 完整构造：先把要配对的支付渠道交给父类连上桥，再检查期数是否合法
    public InstallmentPayment(PayChannel channel, int periods) {
        // 把电视渠道交给父类 Payment 架起桥梁
        super(channel);
        // 防呆校验：分期期数必须大于 1（只分 1 期那就是一次性全款，不叫分期！）
        if (periods <= 1) {
            throw new IllegalArgumentException("periods must be > 1");
        }
        this.periods = periods;
    }

    @Override
    public List<String> pay(String orderId, double amount) {
        // 第 1 步：把总金额平均分成 periods 份，算出每一期要扣多少钱
        double perPeriod = amount / periods;
        // 准备小本本，用来依次收集每一期的扣款凭证
        List<String> steps = new ArrayList<>();
        // 第 2 步：从第 1 期循环到最后 1 期，每一期都顺着桥把“本期金额”交给底层 channel 划走！
        for (int i = 1; i <= periods; i++) {
            // 无论桥对面是微信、支付宝还是刚接入的银联，这行拆账循环都原封不动直接复用
            steps.add("INSTALLMENT[" + i + "/" + periods + "]:" + channel.transfer(orderId, perPeriod));
        }
        // 返回包含每一期扣款记录的完整明细表
        return steps;
    }
}
