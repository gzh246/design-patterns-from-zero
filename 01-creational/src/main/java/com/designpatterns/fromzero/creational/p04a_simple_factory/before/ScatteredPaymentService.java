package com.designpatterns.fromzero.creational.p04a_simple_factory.before;

/**
 * 【反面教材 #04上】到处复制粘贴 if-else 的散装支付服务（ScatteredPaymentService）。
 *
 * 用生活来打比方：
 * 商场里有 4 个柜台：下单柜台、退款柜台、对账柜台、查状态柜台。
 * 因为没有一个专门负责“派发收银员”的总车间（简单工厂），4 个柜台只好各自抄了一份长长的派人名单（if-else）。
 *
 * 事故是怎么发生的？
 * 后来商场新招了“数字人民币”收银员，程序员忙着赶工，改了下单柜台和查状态柜台的名单，
 * 却漏改了复制粘贴出来的退款柜台和对账柜台！
 * 结果客人用数字人民币爽快付了 99 块，想退钱时柜台竟然报错：“不认识数字人民币！”
 */
public class ScatteredPaymentService {

    // ==================== 1 号柜台：下单收款（开发者记得加了数字人民币） ====================
    public String checkout(String payType, double amount) {
        // 先准备一个空位，按客人报的名字挑对应的收银员来站岗
        PayService payService;
        // 【痛点现场】下面这整段 if-else 在本类里被原样复制粘贴了整整 4 份！
        if ("alipay".equals(payType)) {
            payService = new AlipayService();
        } else if ("wechat".equals(payType)) {
            payService = new WechatService();
        } else if ("unionpay".equals(payType)) {
            payService = new UnionPayService();
        } else if ("digital_rmb".equals(payType)) {
            // 这里开发者想起来加了数字人民币，所以下单付款能成功
            payService = new DigitalRmbService();
        } else {
            // 名字不在名单里就直接报错拒绝
            throw new IllegalArgumentException("不支持的支付方式: " + payType);
        }
        // 让挑出来的收银员执行收款动作
        return payService.pay(amount);
    }

    // ==================== 2 号柜台：办理退款（开发者漏改了！事故爆雷点！） ====================
    public String refund(String payType, double amount) {
        // 第 1 步：同样先准备一个收银员空位
        PayService payService;
        // 第 2 步（复制粘贴灾难）：又是同一段名单，但开发者只抄到了银联，彻底忘了加数字人民币！
        if ("alipay".equals(payType)) {
            payService = new AlipayService();
        } else if ("wechat".equals(payType)) {
            payService = new WechatService();
        } else if ("unionpay".equals(payType)) {
            payService = new UnionPayService();
        } else {
            // 【爆雷行！】漏加了 digital_rmb 分支！客人付得了钱却退不了钱，立刻投诉爆炸！
            throw new IllegalArgumentException("不支持的支付方式: " + payType);
        }
        // 第 3 步：让找到的收银员执行原路退款
        return payService.refund(amount);
    }

    // ==================== 3 号柜台：晚上对账（开发者同样漏改了！） ====================
    public String reconcile(String payType) {
        // 第 1 步：准备收银员空位
        PayService payService;
        // 第 2 步（第三份复制粘贴）：同样漏掉了数字人民币分支……
        if ("alipay".equals(payType)) {
            payService = new AlipayService();
        } else if ("wechat".equals(payType)) {
            payService = new WechatService();
        } else if ("unionpay".equals(payType)) {
            payService = new UnionPayService();
        } else {
            // 【第二处爆雷！】财务晚上对账时遇到数字人民币直接崩掉
            throw new IllegalArgumentException("不支持的支付方式: " + payType);
        }
        // 第 3 步：拼出“某渠道已对账”回执
        return "RECONCILED:" + payService.channelName();
    }

    // ==================== 4 号柜台：查询状态（开发者记得改了这一处） ====================
    public String queryStatus(String payType) {
        // 第 1 步：准备收银员空位
        PayService payService;
        // 第 2 步（第四份复制粘贴）：这里恰好记得补上了数字人民币，所以查询状态能通，更加迷惑人！
        if ("alipay".equals(payType)) {
            payService = new AlipayService();
        } else if ("wechat".equals(payType)) {
            payService = new WechatService();
        } else if ("unionpay".equals(payType)) {
            payService = new UnionPayService();
        } else if ("digital_rmb".equals(payType)) {
            // 这一处加了，但上面退款和对账没加——这就是代码到处复制粘贴的最大祸害！
            payService = new DigitalRmbService();
        } else {
            throw new IllegalArgumentException("不支持的支付方式: " + payType);
        }
        // 第 3 步：返回该渠道状态正常的回执
        return "STATUS_OK:" + payService.channelName();
    }
}
