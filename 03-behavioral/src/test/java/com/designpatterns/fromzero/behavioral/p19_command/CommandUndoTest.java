package com.designpatterns.fromzero.behavioral.p19_command;

import com.designpatterns.fromzero.behavioral.p19_command.after.CommandInvoker;
import com.designpatterns.fromzero.behavioral.p19_command.after.ProductPriceService;
import com.designpatterns.fromzero.behavioral.p19_command.after.UpdatePriceCommand;
import com.designpatterns.fromzero.behavioral.p19_command.before.DirectProductPriceService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【小实验场】用两场对比实验，亲眼看看“命令模式（点菜小票 + 橡皮擦）”怎么拯救手抖改价！
 *
 * 实验 1：改造前直接涂改价签，把 99 块手抖改成 9.9 块后，原价彻底蒸发、没法撤回；
 * 实验 2：改造后把改价做成点菜小票摞进历史堆，连续手抖也能连按橡皮擦精准恢复原价！
 */
class CommandUndoTest {

    /** 实验 1：重现改造前的惨案——直接覆写原价，手抖改错后彻底无药可救。 */
    @Test
    void before_directPriceUpdateLosesPreviousPriceWithoutUndo() {
        // 第 1 步：请出改造前“直接拿圆珠笔涂价签”的服务，先给两件商品贴上 99 元原价
        DirectProductPriceService service = new DirectProductPriceService();
        service.initPrice("SKU-1", 99.0);
        service.initPrice("SKU-2", 99.0);

        // 第 2 步：哎呀手抖了！直接调用改价方法，把两件商品错改成了 9.9 元
        service.updatePrice(List.of("SKU-1", "SKU-2"), 9.9);

        // 第 3 步：惨案发生——价格直接被覆写成了 9.9，原来的 99 块彻底蒸发！
        assertEquals(9.9, service.getPrice("SKU-1"));
        assertEquals(9.9, service.getPrice("SKU-2"));
        // 核实它确实没有配备“橡皮擦撤销”功能
        assertFalse(service.supportsUndo());
    }

    /** 实验 2：验证“改价点菜小票 + 历史小票堆”支持连续两次精准撤回原价！ */
    @Test
    void after_updatePriceCommandAndInvokerUndoRestores99() {
        // 第 1 步：请出货架价格管理员和“小票插签座”，两件商品最初标价各不相同（99 元和 129 元）
        ProductPriceService service = new ProductPriceService();
        service.initPrice("SKU-1", 99.0);
        service.initPrice("SKU-2", 129.0);

        // 准备一个空的历史小票插签座，用来叠放执行过的小票
        CommandInvoker invoker = new CommandInvoker();

        // 第 2 步（第 1 张改价小票）：统一调成 99 元——小票背面已偷偷抄好原价（1 号商品 99 元、2 号商品 129 元）
        invoker.execute(new UpdatePriceCommand(service, List.of("SKU-1", "SKU-2"), 99.0));
        // 确认两件商品现在都变成了 99 元
        assertEquals(99.0, service.getPrice("SKU-1"));
        assertEquals(99.0, service.getPrice("SKU-2"));

        // 第 3 步（第 2 张手抖小票）：不小心少打一个 9 改成了 9.9 元——小票背面偷偷抄好原价（两件当时都是 99 元）
        invoker.execute(new UpdatePriceCommand(service, List.of("SKU-1", "SKU-2"), 9.9));
        // 此时价格确实被手抖改成了 9.9 元
        assertEquals(9.9, service.getPrice("SKU-1"));
        assertEquals(9.9, service.getPrice("SKU-2"));
        // 确认历史小票堆里摞着 2 张小票，刚执行的手抖小票正好压在最顶上！
        assertEquals(2, invoker.historySize());

        // 第 4 步（第 1 次按橡皮擦）：抽出最顶上的手抖小票执行 undo()，两件商品一秒擦回 99 元！
        assertTrue(invoker.undoLast());
        assertEquals(99.0, service.getPrice("SKU-1"));
        assertEquals(99.0, service.getPrice("SKU-2"));
        // 小票堆里只剩 1 张更早的小票了
        assertEquals(1, invoker.historySize());

        // 第 5 步（第 2 次按橡皮擦）：继续抽出底下的第 1 张小票，两件商品精准恢复各自最初的 99 元与 129 元！
        assertTrue(invoker.undoLast());
        assertEquals(99.0, service.getPrice("SKU-1"));
        assertEquals(129.0, service.getPrice("SKU-2"));
        // 再多按一次橡皮擦时，小票堆已经空空如也，温柔返回 false 不会报错
        assertFalse(invoker.undoLast());
    }
}
