package com.designpatterns.fromzero.katas.kata01_payment_strategy.reference;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 【第 1 关参考答案 · 升级版收银总台（策略模式 + 注册表查表）】
 * 通关后对比一下你会瞬间感叹：“哇，原来把活儿分清楚这么舒服！”
 * 1. 总台不再亲自算每种支付的手续费，而是维护一本“渠道名 -> 收费员”的通讯录（注册表）。
 * 2. 所有渠道共同的安全底线（空订单、负数/非法金额、空渠道）全守在大门口，一夫当关万夫莫开。
 * 3. 以后要接数字人民币、Apple Pay，只要往通讯录里登记一个新插头，总台代码一行不用动！
 */
public class PaymentService {

    // 为什么用 final？锁死这本通讯录的“本子引用”，保证总台一直用同一本，不会被中途换掉或变成 null。
    // 为什么选 LinkedHashMap 而不是普通 HashMap？因为它能记住登记顺序，查询支持列表时整整齐齐不乱跳！
    private final Map<String, PaymentStrategy> strategies = new LinkedHashMap<>();

    public PaymentService() {
        // 开店默认先把支付宝、微信、银联三位老员工登记进通讯录，老顾客感受不到任何变化
        registerStrategy(new AlipayStrategy());
        registerStrategy(new WechatPayStrategy());
        registerStrategy(new UnionPayStrategy());
    }

    public PaymentService(List<PaymentStrategy> initialStrategies) {
        // 另一个贴心入口（构造器重载）：允许开店时直接自带一批自定义收费员名单！
        // Objects.requireNonNull 就像大门口的点名器，如果别人传来一个 null 列表，当场清晰报错
        Objects.requireNonNull(initialStrategies, "支付策略列表不能为空");
        // 把名单里的每一位收费员挨个登记进通讯录，复用 registerStrategy 的全部安检逻辑
        for (PaymentStrategy strategy : initialStrategies) {
            registerStrategy(strategy);
        }
    }

    public void registerStrategy(PaymentStrategy strategy) {
        // 登记前先查身份证：不能把空对象（null）或没写名字的收费员放进通讯录
        if (strategy == null || strategy.channelCode() == null || strategy.channelCode().isBlank()) {
            throw new IllegalArgumentException("支付策略及渠道编码不能为空");
        }
        // 统一把名字去掉前后空格并转成大写后，用 Map.put 存进通讯录（键=渠道大名，值=收费员对象）；
        // 这样登记时写 "digital_rmb"、结账时写 "DIGITAL_RMB" 也能精准对上号！
        strategies.put(normalizeChannel(strategy.channelCode()), strategy);
    }

    public PaymentReceipt checkout(PaymentRequest request) {
        // ===== 大门统一安检区（所有渠道共享，再也不会出现某家漏检的乌龙）=====
        // 第一关：必须递交了付款单，且订单号不能为空或纯空格
        if (request == null || request.orderId() == null || request.orderId().isBlank()) {
            throw new IllegalArgumentException("订单号不能为空");
        }
        // 第二关：金额必须严格大于 0，把 0、负数以及算出错产生的非法小数全部挡在门外！
        if (request.amount() <= 0 || Double.isNaN(request.amount()) || Double.isInfinite(request.amount())) {
            throw new IllegalArgumentException("支付金额必须大于 0");
        }
        // 第三关：必须说清楚用什么渠道付款（区分“没填渠道 -> 参数不对”与“填了没接入的渠道 -> 暂不支持”）
        if (request.channel() == null || request.channel().isBlank()) {
            throw new IllegalArgumentException("支付渠道不能为空");
        }

        // ===== 按图索骥派发区（彻底告别长串 if-else！）=====
        // 规范化渠道名后用 Map.get 一步查表找到对应的收费员，多加一百种渠道这里也不用改一行字
        String code = normalizeChannel(request.channel());
        PaymentStrategy strategy = strategies.get(code);
        // 如果查表拿到 null，说明这家店还没签约这种付款方式，礼貌抛出“暂不支持”异常
        if (strategy == null) {
            throw new UnsupportedOperationException("未接入的支付方式: " + request.channel());
        }
        // 把真正算手续费、开小票的专业活儿，放心交给对应的收费员去做
        return strategy.pay(request);
    }

    public List<String> supportedChannels() {
        // 动态拍一张当前通讯录里所有渠道名的“只读照片”：
        // List.copyOf 会复制出一份不可修改的新列表，防止外面拿到名单后偷偷增删把总台通讯录搞坏！
        return List.copyOf(strategies.keySet());
    }

    // 内部小工具：统一“去两边空格 + 转大写”，保证大小写怎么写都能认出来
    private String normalizeChannel(String channel) {
        return channel.trim().toUpperCase();
    }
}
