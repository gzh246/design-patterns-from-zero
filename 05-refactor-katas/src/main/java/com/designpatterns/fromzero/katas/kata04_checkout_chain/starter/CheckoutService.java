package com.designpatterns.fromzero.katas.kata04_checkout_chain.starter;

import java.util.ArrayList;
import java.util.List;

/**
 * 【第 4 关练手场 · “一口气乱查”的下单安检总台（请在这里动手重构）】
 * 你好呀！我是顾客点下单后负责审核的总台，但我现在有两个让人头疼的坏毛病：
 * 1. 我把 5 道安检硬塞进同一个大方法里，而且**不会短路**：就算顾客根本没登录（第 1 关就挂了），
 *    我居然还傻傻跑去查地址、查库存、查限购、查风控，把最初真正的报错原因覆盖掉了！
 * 2. 别人想用 addHandler 临时加一个“第 6 关：反黄牛保安”，我竟然什么都没干直接无视！
 */
public class CheckoutService {

    public void addHandler(CheckoutHandler handler) {
        // 坏味道现场：新请来的安检员（比如反黄牛保安）连队都排不上，直接被晾在一边！
        // TODO [给你的小线索]: 试试在类里记住这支安检队伍的“排头 head”和“队尾 tail”！
        // TODO [给你的小线索]: 别忘了两个贴心细节：1）传进来 null 要报错；2）把新节点接到队尾前先把它的 next 清成 null，防止旧链串味！
    }

    public CheckoutResult submit(CheckoutRequest request) {
        // 先检查有没有递交下单档案袋，空包直接拦截
        if (request == null) {
            throw new IllegalArgumentException("下单请求不能为空");
        }
        List<String> executedSteps = new ArrayList<>();
        String failedStep = null;
        String errorMessage = null;

        // TODO [给你的小线索]: 下面 5 道检查（LOGIN -> ADDRESS -> STOCK -> LIMIT -> RISK）全粘在了一起！
        // 试试为每一道检查建一个继承 CheckoutHandler 的小安检员类，并在 CheckoutService 构造方法里按顺序一个个 addHandler 串成链！

        // 第 1 关：检查有没有登录、用户 ID 是不是空的
        executedSteps.add("LOGIN");
        if (!request.loggedIn() || request.userId() == null || request.userId().isBlank()) {
            failedStep = "LOGIN";
            errorMessage = "用户未登录";
        }

        // 重大坏味道：上面第 1 关都失败了，居然没有立刻 return 短路，还继续傻傻往后跑！
        // 结果不仅浪费后面的数据库/风控查询，还会把 failedStep 一路覆盖成最后的 "RISK"！
        // TODO [给你的小线索]: 一旦改成用 CheckoutHandler 串成责任链，只需要把请求交给 head.handle(request, new ArrayList<>())，
        // 父类里 final 的 handle 方法就会自动帮你在第一处出错时瞬间短路返回，是不是超省心？

        // 第 2 关：检查收货地址有没有填
        executedSteps.add("ADDRESS");
        if (request.shippingAddress() == null || request.shippingAddress().isBlank()) {
            failedStep = "ADDRESS";
            errorMessage = "收货地址不能为空";
        }

        // 第 3 关：检查购买件数是否合法且仓库现货够不够
        executedSteps.add("STOCK");
        if (request.quantity() <= 0 || request.quantity() > request.availableStock()) {
            failedStep = "STOCK";
            errorMessage = "库存不足或购买数量非法";
        }

        // 第 4 关：检查有没有超过单人限购上限
        executedSteps.add("LIMIT");
        if (request.quantity() > request.userLimit()) {
            failedStep = "LIMIT";
            errorMessage = "超出单人限购数量";
        }

        // 第 5 关：检查风控分数是不是 >= 80（高风险账号拦截）
        executedSteps.add("RISK");
        if (request.riskScore() >= 80) {
            failedStep = "RISK";
            errorMessage = "触发风控拦截";
        }

        // 兜底汇总：因为前面没短路，这里返回的往往只是“最后覆盖上去的那个错误”
        if (failedStep != null) {
            return new CheckoutResult(false, failedStep, errorMessage, List.copyOf(executedSteps));
        }
        return new CheckoutResult(true, null, "下单校验全部通过", List.copyOf(executedSteps));
    }
}
