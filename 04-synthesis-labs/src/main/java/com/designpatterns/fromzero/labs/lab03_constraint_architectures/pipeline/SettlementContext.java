package com.designpatterns.fromzero.labs.lab03_constraint_architectures.pipeline;

import com.designpatterns.fromzero.labs.lab03_constraint_architectures.PostPayTaskState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 【辅助道具，先不用细看】在流水线上传来传去的“加工大托盘”（管道上下文）
 *
 * 为什么流水线（管道模式）一定要有这个托盘？
 * 因为每一站不是各干各的，而是“下一站要拿上一站刚算出来的数字接着干活”！
 * - 出发前：托盘里放着大账本（state）和优惠券减免金额（discountAmount）；
 * - 经过第 1 站：工人算出“折后真正掏了多少钱（actualPaidAmount）”，写好放进托盘；
 * - 经过第 2 站：工人看着托盘里的实付金额，算出应得积分（pointsEarned），也放进托盘；
 * - 经过第 3、4 站：直接从托盘里抓出这些算好的现成数字，发通知、写总账单（summary）！
 */
public class SettlementContext {

    // 托盘里装着的订单共享大账本（查原价、扣库存、记通知和审计账都靠它）
    private final PostPayTaskState state;
    // 买家这次用的优惠券一共减了多少钱（出发前就放进托盘的原料）
    private final double discountAmount;
    // 第 1 站算出来的半成品：原价减去优惠后，买家真正掏了多少钱
    private double actualPaidAmount;
    // 第 2 站算出来的半成品：按实付金额折算出来，这次一共赚了多少积分
    private int pointsEarned;
    // 第 4 站打包出来的最终成品：写进财务总账的一句话汇总单
    private String summary;
    // 托盘上的“过站盖章记录”：每走完一站就盖一个章，证明一站都没漏
    private final List<String> stageHistory = new ArrayList<>();

    public SettlementContext(PostPayTaskState state, double discountAmount) {
        this.state = state;
        this.discountAmount = discountAmount;
    }

    public PostPayTaskState getState() {
        return state;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getActualPaidAmount() {
        return actualPaidAmount;
    }

    public void setActualPaidAmount(double actualPaidAmount) {
        this.actualPaidAmount = actualPaidAmount;
    }

    public int getPointsEarned() {
        return pointsEarned;
    }

    public void setPointsEarned(int pointsEarned) {
        this.pointsEarned = pointsEarned;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    // 托盘每离开一个工位，就在过站表上盖一个章
    public void recordStage(String stageName) {
        stageHistory.add(stageName);
    }

    public List<String> getStageHistory() {
        return Collections.unmodifiableList(stageHistory);
    }
}
