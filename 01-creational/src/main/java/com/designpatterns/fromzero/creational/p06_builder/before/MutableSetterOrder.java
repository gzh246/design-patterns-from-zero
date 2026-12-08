package com.designpatterns.fromzero.creational.p06_builder.before;

import java.util.List;

/**
 * 【反面教材·二 #06】先建空壳再一个个 setXxx 的“裸奔订单”（MutableSetterOrder）。
 *
 * 有的同学想：“16 个参数太难背，那我先 new 一个空订单，再一个个调用 setBuyerName / setItems 不就清楚了吗？”
 * 听起来不错，其实暗藏两颗大雷，治标不治本：
 * 1. 半成品漏洞：刚 new 出来时所有格子都是空的，只填了买家名字就忘填商品和电话，没人拦你，半成品直接溜走！
 * 2. 随时会被偷偷涂改：订单没有“盖章封口”，哪怕结完账发给仓库了，后面谁拿到它都能调用 setTotalAmount 或往 items 里偷偷塞免费商品！
 */
public class MutableSetterOrder {

    // 【暗坑汇总】没有任何字段加 final，既允许漏填变成“半成品”，又允许事后被任何人随意涂改！
    // 买家姓名（刚 new 出来时是 null）
    private String buyerName;
    // 买家手机号（忘调 setPhone 也没人拦！）
    private String phone;
    // 订单商品列表（不仅可能漏填成 null，就算填了也能被外部直接 .add() 偷偷加塞商品！）
    private List<String> items;
    // 订单总金额（没封口，谁都能随时改成别的价格）
    private double totalAmount;

    // 下面全是敞开的读写口：随时能改价，甚至能通过 getItems().add(...) 往清单里偷塞免费商品
    public String getBuyerName() {
        return buyerName;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<String> getItems() {
        return items;
    }

    public void setItems(List<String> items) {
        this.items = items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
}
