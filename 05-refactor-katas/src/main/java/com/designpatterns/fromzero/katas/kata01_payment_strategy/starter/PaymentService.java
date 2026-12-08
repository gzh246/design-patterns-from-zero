package com.designpatterns.fromzero.katas.kata01_payment_strategy.starter;

import java.util.List;

/**
 * 【第 1 关练手场 · “带病”的收银总台（请在这里动手重构）】
 * 你好呀！我是这家商店现在的收银总台，但我身上藏着几个经典“代码坏味道”，等你拿手电筒一个个找出来修好：
 * 1. 我把支付宝、微信、银联三种算账规矩全塞在同一个长长的 if-else 里，以后每加一种付款方式都得开膛破肚改我。
 * 2. 别人通过 registerStrategy 送来新付款方式时，我居然什么都没存，直接丢进了垃圾桶！
 * 3. 因为各分支的检查代码是复制粘贴的，银联分支一不小心漏掉了“不能付 0 元或负数”的门禁，坏人就能白嫖！
 *
 * 小提示：重构完成后跑 -Pverify-starter，看到 Kata01StarterAcceptanceTest 全绿就通关啦！
 */
public class PaymentService {

    public void registerStrategy(PaymentStrategy strategy) {
        // 坏味道现场：这个方法现在是个“空口袋”，别人辛苦送来的新支付插头被直接扔掉了！
        // TODO [给你的小线索]: 想想家里怎么快速找到对应的钥匙？用一个“渠道名 -> 策略对象”的登记本（比如 Map）存起来怎么样？
        // TODO [给你的小线索]: 顺便想想：万一别人传个 null 或者空白渠道名进来，要不要在门口直接拦住？大小写不统一（比如 "digital_rmb" 和 "DIGITAL_RMB"）怎么对齐？
    }

    public PaymentReceipt checkout(PaymentRequest request) {
        // 先检查有没有递纸条、订单号是不是空的（blank 表示全是空格也不算填写哦）
        if (request == null || request.orderId() == null || request.orderId().isBlank()) {
            throw new IllegalArgumentException("订单号不能为空");
        }
        // TODO [给你的小线索]: 仔细看看下面漏了啥！如果顾客没填支付渠道（null 或空字符串），这里居然没拦住，后面会报错类型不对！
        // TODO [给你的小线索]: 还有“金额必须大于 0（把负数和算出错产生的非法小数一起挡在门外）”这是所有渠道共同的底线，放在这里当总门卫，是不是比抄到每个 if 里安全多了？
        String channel = request.channel() == null ? "" : request.channel().trim().toUpperCase();

        // TODO [给你的小线索]: 下面这一大串 if / else if 就像把所有家电的电线死死焊在墙里，每多一个新渠道就得砸墙！
        // TODO [给你的小线索]: 试试把支付宝、微信、银联各自拆成实现 PaymentStrategy 接口的独立小帮手，这里只负责“按名字查登记本并叫它干活”。
        if ("ALIPAY".equals(channel)) {
            if (request.amount() <= 0) {
                throw new IllegalArgumentException("支付金额必须大于 0");
            }
            // 支付宝规矩：VIP 免费，普通顾客收 0.6% 手续费并四舍五入保留两位小数
            double fee = request.vip() ? 0.0 : round2(request.amount() * 0.006);
            return new PaymentReceipt(request.orderId(), "ALIPAY", request.amount(), fee, "PAID");
        } else if ("WECHAT".equals(channel)) {
            if (request.amount() <= 0) {
                throw new IllegalArgumentException("支付金额必须大于 0");
            }
            // 微信规矩：和支付宝一样，VIP 免费，普通顾客收 0.6% 手续费
            double fee = request.vip() ? 0.0 : round2(request.amount() * 0.006);
            return new PaymentReceipt(request.orderId(), "WECHAT", request.amount(), fee, "PAID");
        } else if ("UNIONPAY".equals(channel)) {
            // 重大漏洞现场：当年程序员复制粘贴分支时，手抖把“金额 <= 0 就拦截”的那两行漏掉了！
            // 结果有人用银联付 -50 元，收银台居然笑眯眯打印了“已付款”小票！
            // TODO [给你的小线索]: 这就是把公共校验分散在各个分支的惨痛教训——把校验提到 checkout 入口统一把关，这个洞自然就补上啦。
            double fee = round2(request.amount() * 0.003);
            return new PaymentReceipt(request.orderId(), "UNIONPAY", request.amount(), fee, "PAID");
        } else {
            // 登记本里查不到的渠道，只能遗憾告诉顾客“本店暂不支持这种付款方式”
            throw new UnsupportedOperationException("未接入的支付方式: " + request.channel());
        }
    }

    public List<String> supportedChannels() {
        // TODO [给你的小线索]: 这里的清单是拿马克笔写死在木板上的，就算新注册了“数字人民币”，这块木板也不会自动多出一行字！
        // TODO [给你的小线索]: 等你建好策略登记本后，记得直接从登记本里动态抄一份只读名单返回哦。
        return List.of("ALIPAY", "WECHAT", "UNIONPAY");
    }

    // 小工具：把小数四舍五入到“分”（小数点后两位），比如 3.004 变成 3.0
    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
