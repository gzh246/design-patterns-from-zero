package com.designpatterns.fromzero.behavioral.p18_chain.after;

/**
 * 【角色自我介绍】我是“游乐园安检门通用模板”（责任链节点的抽象父类）。
 *
 * 生活比喻：游乐园门口不再用一堵水泥墙糊死 5 道检查，而是做成 5 座可以自由拼装的独立安检门！
 * 游客从第一道门往里走，每道安检门只查自己负责的一件事，结果永远只有两种：
 * - 查出问题 → 当场大喊“不准进！”直接拦下返回，后面的安检门压根不用再白忙活；
 * - 检查过关 → 调用 handleNext(OrderRequest) 把游客递给下一道门（next）继续查！
 */
public abstract class OrderHandler {

    /** 我身后紧挨着的那一道安检门；如果是 null，就说明我已经是最后一道压轴大门啦！ */
    protected OrderHandler next;

    /** 把“下一道安检门”扣在我的后面，并把下一道门返回出来，方便一节节往下接。 */
    public OrderHandler setNext(OrderHandler next) {
        this.next = next;
        return next;
    }

    /**
     * 乐高积木式“串门小助手”：把一堆独立的安检门按你喜欢的顺序首尾连成一条长龙，
     * 最后返回排在最前面的那第一道入口大门（链头）。
     */
    public static OrderHandler link(OrderHandler first, OrderHandler... rest) {
        // 先捏住最前面第一道门作为当前尾节点
        OrderHandler head = first;
        // 依次把后面的每一道门扣到前一道门的身后
        for (OrderHandler nextHandler : rest) {
            head.setNext(nextHandler);
            head = nextHandler;
        }
        // 把整条安检长龙的“第一道入口门”交出去，游客从这里进门
        return first;
    }

    /** 每道具体的安检门必须自己实现的“检票动作”。 */
    public abstract OrderResult handle(OrderRequest request);

    /**
     * 过关递棒子：
     * 如果身后还有下一道门，就把通关表交给下一道门继续查（next.handle(request)）；
     * 如果身后已经没门了（next == null），恭喜全部通关，盖上“正式建单”大章发门票！
     */
    protected OrderResult handleNext(OrderRequest request) {
        if (next == null) {
            // 已经走完最后一道安检门，万事俱备，正式创建订单！
            request.recordStep("CREATE_ORDER");
            return OrderResult.ok("ORD-" + request.getUserId(), request.getTrace());
        }
        // 把接力棒稳稳递给下一道安检门
        return next.handle(request);
    }
}
