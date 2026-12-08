package com.designpatterns.fromzero.creational.p04a_simple_factory.after;

/**
 * 【正确示范 #04上】简单工厂——全商场唯一的“专管造收银员的派工车间”（PaymentFactory）。
 *
 * 用生活来打比方：
 * 以前 4 个柜台各自瞎抄名单，改了东头忘西头；现在把所有“按名字派收银员”的活全收归这 1 个车间管！
 * 上线数字人民币时，只改车间里这 1 处，全商场 4 个柜台瞬间全部打通！
 *
 * 【小预告·简单工厂的天花板（引出 #04下 工厂方法）】
 * 以后要是再加海外渠道（比如 PayPal / ApplePay），你还是得跑回车间里修改 create(String) 的 if-else，
 * 等渠道多了车间会越来越臃肿——下一节我们用“工厂方法”把这坨 if-else 彻底消灭！
 */
// final class = 贴上“不许随便继承改装”封条的工具类
public final class PaymentFactory {

    // private 构造方法 = 把大门锁上，不准外面随便 new 一个车间对象出来（直接用类名喊静态方法就行）
    private PaymentFactory() {
    }

    // static = 全班共用的公共窗口，不用先买车间对象，直接喊 PaymentFactory.create("alipay") 就能领人！
    public static PayService create(String payType) {
        // 【拆雷核心】全系统所有 new 具体收银员的代码收口到这唯一一处，彻底消灭“改了下单忘了退款”！
        // 第 1 步：挨个核对客人报的渠道名，对上哪个就派哪个收银员上岗
        if ("alipay".equals(payType)) {
            return new AlipayService();
        } else if ("wechat".equals(payType)) {
            return new WechatService();
        } else if ("unionpay".equals(payType)) {
            return new UnionPayService();
        } else if ("digital_rmb".equals(payType)) {
            // 新加数字人民币只需在这里补这 1 处，4 个业务柜台立刻全部受益
            return new DigitalRmbService();
        }
        // 第 2 步：名字不在车间名册里，统一清晰地报错提醒，不糊弄过去
        throw new IllegalArgumentException("不支持的支付方式: " + payType);
    }
}
