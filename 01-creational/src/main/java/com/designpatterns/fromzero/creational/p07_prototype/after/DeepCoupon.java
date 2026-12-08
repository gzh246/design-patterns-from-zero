package com.designpatterns.fromzero.creational.p07_prototype.after;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 【正确示范 #07】连屋子带家具整栋重盖的“深拷贝”大促优惠券（DeepCoupon）。
 *
 * 用生活来打比方：
 * 吸取了浅拷贝“只抄门牌号导致几百张券全串味”的惨痛教训，我们彻底绕开坑多难用的 Cloneable，
 * 给出两种在真实项目里最稳的“深拷贝”绝招，把适用商品清单（applicableSkuIds）和嵌套门槛小册子（CouponRule）统统彻底隔开：
 * 1. 绝招一·拷贝构造方法（deepCopy()）：亲手给新券盖一间新的商品屋（new ArrayList）并抄一本新门槛小册子（new CouponRule），速度飞快；
 * 2. 绝招二·序列化深拷贝（deepCopyViaSerialization()）：把整张券连同里面套娃的子对象压扁成 01 字节装盒再拆盒还原，套娃再深也不怕漏拷！
 */
public class DeepCoupon implements Serializable {

    // 【辅助代码，先不用细看】序列化版本号
    @Serial
    private static final long serialVersionUID = 1L;

    // 优惠券编号
    private String couponCode;
    // 优惠减免金额
    private double discountAmount;
    // 适用商品列表（深拷贝后每张券各占一间独立屋子，互不串门！）
    private List<String> applicableSkuIds;
    // 嵌套的使用门槛规则小册子（深拷贝后同样每张券各有一本独立册子！）
    private CouponRule rule;

    // 普通构造方法：一建好券就把外部传进来的清单和规则各抄一份新的，防止外部偷偷改原件污染本券
    public DeepCoupon(String couponCode, double discountAmount, List<String> applicableSkuIds, CouponRule rule) {
        this.couponCode = couponCode;
        this.discountAmount = discountAmount;
        // 用 new ArrayList<>(...) 盖一间属于本券自己的新屋子
        this.applicableSkuIds = new ArrayList<>(applicableSkuIds);
        // 用拷贝构造方法抄一本属于本券自己的新门槛小册子
        this.rule = new CouponRule(rule);
    }

    // ==================== 【拆雷绝招一：拷贝构造方法做深拷贝（推荐，性能最高！）】 ====================
    // 不再用坑多难控的 super.clone() 只抄门牌号，而是明明白白把所有引用字段统统 new 一份全新的！
    public DeepCoupon(DeepCoupon source) {
        // 第 1 步：字符串不可变、double 是数值，直接抄过来就天然安全
        this.couponCode = source.couponCode;
        this.discountAmount = source.discountAmount;
        // 第 2 步（关键拆雷！）：重新 new 一个独立 ArrayList 搬运所有商品，新旧券从此各住各屋！
        this.applicableSkuIds = new ArrayList<>(source.applicableSkuIds);
        // 第 3 步（多层嵌套拆雷！）：把肚子里套着的 CouponRule 也重新抄出一本新小册子！
        this.rule = new CouponRule(source.rule);
    }

    // 给调用方提供的顺手小按钮：喊一声 template.deepCopy()，背后就走上面的拷贝构造方法快速深拷贝！
    public DeepCoupon deepCopy() {
        return new DeepCoupon(this);
    }

    // ==================== 【拆雷绝招二：序列化深拷贝（套娃很多层时最省心！）】 ====================
    // 把整张券连同里面所有嵌套列表、子对象打包再拆包，自动还原出一整套全新对象，不会漏拷任何一层；
    // 代价是比拷贝构造稍慢，且整条嵌套链上的类都要实现 Serializable。
    public DeepCoupon deepCopyViaSerialization() {
        // 【辅助代码，先不用细看】下面是标准的字节流打包再拆包过程，记住它能整棵对象树深拷贝就行
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
                oos.writeObject(this);
            }
            try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
                return (DeepCoupon) ois.readObject();
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("序列化深拷贝失败", e);
        }
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public List<String> getApplicableSkuIds() {
        return applicableSkuIds;
    }

    public CouponRule getRule() {
        return rule;
    }
}
