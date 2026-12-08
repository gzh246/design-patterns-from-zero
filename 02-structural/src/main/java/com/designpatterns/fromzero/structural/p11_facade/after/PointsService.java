package com.designpatterns.fromzero.structural.p11_facade.after;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【角色自我介绍 · 门面重构版 · 子系统 4】嗨，我是幕后的 4 号智能电器——“会员积分糖果机”！
 * 现在门面按钮把“最后发积分”焊死在了标准流程的最后一步，客人再也不会被漏发积分了；
 * 而且如果客服想单独给某位老顾客补发积分，照样可以直接来按我的按钮，门面绝不拦着！
 */
public class PointsService {
    // 记录每位会员攒下的总积分
    private final Map<String, Integer> userPoints = new HashMap<>();
    // 动作录像带：记录发积分这一步有没有稳稳跑完
    private final List<String> trace;

    public PointsService(List<String> trace) {
        this.trace = trace;
    }

    // 按实付金额的整数部分给会员加积分，并把结果记进录像带
    public int grantPoints(String userId, double paidAmount) {
        // 抹去小数点后的零头（比如 299.5 元得 299 分）
        int points = (int) Math.floor(paidAmount);
        userPoints.merge(userId, points, Integer::sum);
        trace.add("POINTS_GRANTED:" + userId + "+" + points);
        return points;
    }

    public int getPoints(String userId) {
        return userPoints.getOrDefault(userId, 0);
    }
}
