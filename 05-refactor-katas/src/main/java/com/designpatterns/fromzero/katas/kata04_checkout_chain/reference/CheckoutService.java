package com.designpatterns.fromzero.katas.kata04_checkout_chain.reference;

import java.util.ArrayList;
import java.util.Objects;

/**
 * 【第 4 关参考答案 · 安检大队长（责任链组装与调度总台）】
 * 看看重构后的总台变得多苗条！它自己一行校验 if 都不写，只专心做两件事：
 * 1. 管理这支安检队伍的排头（head）和队尾（tail），随时欢迎新风控安检员排到队尾！
 * 2. 接到顾客下单申请时，发一张全新的空白打卡纸（new ArrayList<>()）交到排头手里启动接力！
 */
public class CheckoutService {

    // 为什么同时记住 head（排头）和 tail（队尾）？
    // 客人来安检时直接找排头 head；新保安来入队时直接接在队尾 tail 后面，一步到位，不用从头数到尾！
    private CheckoutHandler head;
    private CheckoutHandler tail;

    public CheckoutService() {
        // 开店默认把 5 位基础安检员按“便宜的放前面、耗时的风控放后面”的顺序排成一队：
        // 1) 登录 -> 2) 地址 -> 3) 库存 -> 4) 限购 -> 5) 风控；每多一关只调用 addHandler，清爽极了！
        addHandler(new LoginCheckHandler());
        addHandler(new AddressCheckHandler());
        addHandler(new StockCheckHandler());
        addHandler(new LimitCheckHandler());
        addHandler(new RiskCheckHandler());
    }

    public void addHandler(CheckoutHandler handler) {
        // 先防空指针：不能把一个空气（null）塞进安检队伍里
        Objects.requireNonNull(handler, "校验节点不能为空");
        // 超细心的防坑动作：先把新保安的 next 清空成 null！
        // 万一这位保安之前站过别的队伍、手里还牵着旧尾巴，清零就能防止串链或者首尾相连转成死循环！
        handler.setNext(null);
        if (head == null) {
            // 如果队伍现在是空的，那它既是排头又是队尾
            head = handler;
            tail = handler;
        } else {
            // 如果队伍里已经有人了，就让现在的队尾牵起它的手，然后它成为新队尾
            tail.setNext(handler);
            tail = handler;
        }
    }

    public CheckoutResult submit(CheckoutRequest request) {
        // 入口安检：连档案袋都没传，直接抛异常拒绝
        if (request == null) {
            throw new IllegalArgumentException("下单请求不能为空");
        }
        // 边界防御：万一有人造了一条“零关卡”的空链，就友好地直接放行
        if (head == null) {
            return new CheckoutResult(true, null, "无校验规则，直接放行", java.util.List.of());
        }
        // 重点细节：每次下单都现场 new 一张全新的打卡纸 ArrayList 递给排头，
        // 这样同时有 100 位顾客下单时，大家的打卡记录互相隔离，绝不会串单污染！
        return head.handle(request, new ArrayList<>());
    }
}
