package com.designpatterns.fromzero.creational.p04b_factory_method.before;

/**
 * 【反面教材 #04下】写死了名单的“铁板一块简单工厂”（RigidSimpleFactory）。
 *
 * 用生活来打比方：
 * 这就像全公司只有 1 间大杂烩派工车间，墙上死死刻着 3 个名字：支付宝、微信、银联。
 * 以后只要海外组想接 PayPal、国内组想接数字人民币，所有团队都得扛着电钻挤进这同一间屋子去改墙上的 if-else！
 * 不仅天天互相撞车打架，一不小心手抖还会把原本好好的支付宝代码给改坏；
 * 更气人的是：如果不回头改这个类，任何新渠道压根塞不进来——这就是违背了“开闭原则（欢迎加新类，别乱改老代码）”！
 */
// final class = 不允许别人继承的工具车间
public final class RigidSimpleFactory {

    // private 构造方法 = 把大门锁上，不准外面随便 new 车间对象
    private RigidSimpleFactory() {
    }

    // static = 全班共用的公共窗口，直接喊 RigidSimpleFactory.create("alipay") 就能领收银员
    public static PayService create(String payType) {
        // 【痛点现场】老渠道被硬写死在 if-else 里：
        // 每新增一种新渠道，就必须亲自打开这个老文件往上加 else if，既容易冲突又有误伤老功能的风险！
        if ("alipay".equals(payType)) {
            return new AlipayService();
        } else if ("wechat".equals(payType)) {
            return new WechatService();
        } else if ("unionpay".equals(payType)) {
            return new UnionPayService();
        }
        // 只要名字没提前写死在上面（比如新来的 digital_rmb），直接报错拦在门外！
        throw new IllegalArgumentException("未在简单工厂硬编码注册的支付方式: " + payType);
    }
}
