package com.designpatterns.fromzero.behavioral.p18_chain.before;

import java.util.ArrayList;
import java.util.List;

/**
 * 【角色自我介绍】我是改造前的“水泥浇死的一体式安检通道”（反面教材）。
 *
 * 生活比喻：好比游乐园门口本来有 5 道安检门（查登录、查地址、查库存、查限购、查风控），
 * 结果施工队把它们全浇筑在同一堵水泥墙（同一个 submitOrder 方法）里了！
 * 以后临时想加一道“实名认证门”，或者秒杀活动想把“风控门”搬到最前面、撤掉“限购门”，
 * 不拿电钻把这堵老墙砸开重砌，根本办不到！
 */
public class MonolithicOrderSubmitter {

    /** 装检查结果的小纸条：成没成功、提示语是什么、一路走过了哪几步。 */
    public record SubmitOutcome(boolean success, String message, List<String> checkedSteps) {
    }

    /** 把 5 道检查死死焊在一起的下单方法，顺序不能换，也不能随便加减关卡。 */
    public SubmitOutcome submitOrder(boolean loggedIn,
                                     boolean hasAddress,
                                     int stock,
                                     int quantity,
                                     int limit,
                                     boolean highRisk,
                                     boolean requireRealNameCheck) {
        // 想临时多加一道“实名认证门”？老代码里没预留插槽，只能直接报错罢工！
        if (requireRealNameCheck) {
            throw new UnsupportedOperationException(
                    "Cannot insert RealNameCheck or reorder/skip gates without editing MonolithicOrderSubmitter.submitOrder()");
        }
        // 记录本次检查走过了哪几道步骤
        List<String> steps = new ArrayList<>();

        // 写死的第 1 关：查有没有登录
        steps.add("LOGIN");
        if (!loggedIn) {
            return new SubmitOutcome(false, "请先登录", steps);
        }
        // 写死的第 2 关：查有没有填收货地址
        steps.add("ADDRESS");
        if (!hasAddress) {
            return new SubmitOutcome(false, "请填写收货地址", steps);
        }
        // 写死的第 3 关：查仓库货够不够买
        steps.add("STOCK");
        if (stock < quantity) {
            return new SubmitOutcome(false, "商品库存不足", steps);
        }
        // 写死的第 4 关：查有没有买超每人限购数量
        steps.add("LIMIT");
        if (quantity > limit) {
            return new SubmitOutcome(false, "超出限购数量", steps);
        }
        // 写死的第 5 关：查这笔交易是不是高风险黄牛单
        steps.add("RISK");
        if (highRisk) {
            return new SubmitOutcome(false, "交易存在风险", steps);
        }

        // 全部 5 关都过了，才算下单成功
        steps.add("CREATE_ORDER");
        return new SubmitOutcome(true, "下单成功", steps);
    }
}
