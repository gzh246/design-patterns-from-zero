package com.designpatterns.fromzero.structural.p11_facade.before;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【角色自我介绍 · 反面教材版 · 子系统 4】嗨，我是智能家居里的 4 号电器——“会员积分糖果机”！
 * 客人每次买完东西付完钱，按花掉的整数块钱送等额积分（比如花 299.5 元送 299 分）。
 * 痛点在于：没有“一键按钮”替大家记着最后还要按我一下，粗心的调用方经常漏掉我，害得客人白买没拿到积分！
 */
public class PointsService {
    // 每位会员的积分存钱罐：用户编号 -> 累计积分
    private final Map<String, Integer> userPoints = new HashMap<>();
    // 动作录像带：记录发积分这一步有没有执行
    private final List<String> trace;

    public PointsService(List<String> trace) {
        this.trace = trace;
    }

    // 按实付金额向下取整发积分，并返回本次新发了多少分
    public int grantPoints(String userId, double paidAmount) {
        // Math.floor 向下抹掉小数角分，只算整数元对应的积分
        int points = (int) Math.floor(paidAmount);
        // 往这位用户的积分罐里累加新积分，并在录像带记一笔
        userPoints.merge(userId, points, Integer::sum);
        trace.add("POINTS_GRANTED:" + userId + "+" + points);
        return points;
    }

    public int getPoints(String userId) {
        return userPoints.getOrDefault(userId, 0);
    }
}
