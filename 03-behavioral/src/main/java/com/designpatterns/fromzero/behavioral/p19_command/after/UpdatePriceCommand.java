package com.designpatterns.fromzero.behavioral.p19_command.after;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 【角色自我介绍】我是一张“批量改价小票 + 橡皮擦”（具体命令对象）。
 *
 * 生活比喻：店员想“把这批商品改成 9.9 块”，不再空口去改，而是把这件事写成我这张小票！
 * 我最聪明的地方是：真正动手改价前，会先在小票背面偷偷记下“改之前的原价是 99 块和 129 块”；
 * 以后要是发现手抖改错了，拿出我调用 undo()，一秒就能擦回各自原来的价格！
 */
public class UpdatePriceCommand implements Command {

    // 小票要交给哪位货架管理员去干活
    private final ProductPriceService service;
    // 这张小票打算改哪几件商品（商品编号清单）
    private final List<String> skuIds;
    // 打算把它们改成多少钱
    private final double newPrice;
    // 秘密武器（写在小票背面的“后悔药”）：记下改价前每件商品各自的原价！
    // 有了这份留底，哪怕 10 件商品原来标价各不相同，undo() 也能原汁原味全部擦回去。
    private Map<String, Double> oldPrices;

    /** 开一张改价小票：写清楚交给谁干、改哪几件货、改成多少钱。 */
    public UpdatePriceCommand(ProductPriceService service, List<String> skuIds, double newPrice) {
        this.service = Objects.requireNonNull(service, "service must not be null");
        // 复制成只读商品清单，防止小票开好后外面偷偷改清单
        this.skuIds = List.copyOf(Objects.requireNonNull(skuIds, "skuIds must not be null"));
        this.newPrice = newPrice;
    }

    @Override
    public void execute() {
        // 第 1 步（先在小票背面偷偷留底）：改价前，先把这批商品现在的原价拍张快照记下来！
        this.oldPrices = service.snapshotPrices(skuIds);
        // 第 2 步（再正式改价）：请货架管理员把新价签贴上去
        service.batchUpdatePrice(skuIds, newPrice);
    }

    @Override
    public void undo() {
        // 防呆提醒：小票还没执行过、背面还是白纸呢，总不能凭空擦回去，直接报错提示
        if (oldPrices == null) {
            throw new IllegalStateException("Cannot undo a command that has not been executed");
        }
        // 亮出橡皮擦：照着小票背面记下的老价格，把每件商品一秒恢复原样！
        service.restorePrices(oldPrices);
    }
}
