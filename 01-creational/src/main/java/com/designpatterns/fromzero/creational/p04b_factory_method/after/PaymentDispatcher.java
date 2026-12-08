package com.designpatterns.fromzero.creational.p04b_factory_method.after;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【正确示范·前台总调度台 #04下】支付调度器（PaymentDispatcher）。
 *
 * 用生活来打比方：
 * 调度台自己不造任何收银员，也不写一长串 if-else！
 * 它手里只有一本“招牌名 -> 专属小车间”花名册（Map<String, PayFactory>）。
 * 以后不管是数字人民币团队还是海外 PayPal 团队，自己建好专属小车间来前台登记（register）就行，
 * 总调度台和老车间一行代码都不用动——这就是真正兑现了“开闭原则”！
 */
public class PaymentDispatcher {

    // 【拆雷核心】前台花名册：左边记渠道招牌名（比如 "alipay"），右边挂对应的专属小车间。
    // 实战里 Spring 框架会自动把项目里所有 PayFactory 都收进类似的 Map，彻底消灭硬编码 if-else！
    private final Map<String, PayFactory> factories = new HashMap<>();

    // 构造方法：开店时可以把一批初始小车间一次性全部登记进花名册
    public PaymentDispatcher(List<PayFactory> initialFactories) {
        if (initialFactories != null) {
            // 逐个把小车间请进门登记备案
            for (PayFactory factory : initialFactories) {
                register(factory);
            }
        }
    }

    // static 快捷开店法：不用自己手动拼列表，直接用类名调用就能得到自带国内老三样（支/微/银）的调度台
    public static PaymentDispatcher withDefaultDomesticFactories() {
        return new PaymentDispatcher(List.of(
                new AlipayFactory(),
                new WechatFactory(),
                new UnionPayFactory()
        ));
    }

    // 【扩展大门】欢迎任何新开张的专属小车间随时来前台报到登记（完全不用改老代码！）
    public void register(PayFactory factory) {
        // 第 1 步（入口安检）：车间本身不能是空的，招牌名也不能是空的或全是空格，防呆防误填
        if (factory == null || factory.payType() == null || factory.payType().isBlank()) {
            throw new IllegalArgumentException("工厂及其 payType 不能为空");
        }
        // 第 2 步：把“招牌名 -> 专属车间”正式写进花名册
        factories.put(factory.payType(), factory);
    }

    // 客人来付钱时走这里：全程没有一行 if-else！
    public String pay(String payType, double amount) {
        // 第 1 步：拿客人报的渠道名翻花名册，直接找到对应的专属小车间
        PayFactory factory = factories.get(payType);
        // 第 2 步：如果花名册里没登记过这个渠道，礼貌报错提醒
        if (factory == null) {
            throw new IllegalArgumentException("未注册的支付方式: " + payType);
        }
        // 第 3 步（多态魔法）：喊这个小车间造出自家收银员（create），再让收银员收钱（pay）！
        // 调度台完全不知道背后到底是支付宝还是海外 PayPal，只认两张统一合同就搞定全部渠道！
        return factory.create().pay(amount);
    }
}
