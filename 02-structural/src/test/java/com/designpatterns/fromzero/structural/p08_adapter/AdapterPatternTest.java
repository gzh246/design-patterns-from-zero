package com.designpatterns.fromzero.structural.p08_adapter;

import com.designpatterns.fromzero.structural.p08_adapter.after.OrderDispatchService;
import com.designpatterns.fromzero.structural.p08_adapter.after.SfShipping;
import com.designpatterns.fromzero.structural.p08_adapter.after.Shipping;
import com.designpatterns.fromzero.structural.p08_adapter.after.SunxindaAdapter;
import com.designpatterns.fromzero.structural.p08_adapter.after.SunxindaClient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【故事剧场 · 适配器模式】出国旅游带不带“电源转接头”，差别到底有多大？
 * 下面 3 场小戏，带你亲眼看看：没转接头怎么当场卡壳，套上转接头怎么丝滑通电！
 * 小贴士：测试里的 assertTrue / assertEquals / assertThrows 就像“考官打分尺”，
 * 用来自动核对程序跑出来的结果是不是跟咱预期的一模一样！
 */
class AdapterPatternTest {

    /**
     * 【第 1 场戏 · 先演事故】没有电源转接头时，把外国插座（顺心达）硬塞给调度员会怎样？
     */
    @Test
    void before_sunxindaClientIsIncompatibleWithShippingInterface() {
        // 摆好道具：旧版调度员、天生合拍的顺丰、长相不合群的顺心达工具包
        var beforeDispatcher = new com.designpatterns.fromzero.structural.p08_adapter.before.OrderDispatchService();
        var sf = new com.designpatterns.fromzero.structural.p08_adapter.before.SfShipping();
        var sunxinda = new com.designpatterns.fromzero.structural.p08_adapter.before.SunxindaClient();

        // 对照实验：先试老熟人顺丰——它签了咱家 Shipping 合同，一插就通电发货
        String sfTracking = beforeDispatcher.dispatch(sf, "北京市朝阳区建国路88号", 2.5);
        // 考官验货：顺丰单号必须以 "SF-" 开头
        assertTrue(sfTracking.startsWith("SF-"));

        // 事故重演：把没套转接头的顺心达硬塞进来，预期当场报错拦住
        UnsupportedOperationException ex = assertThrows(
                UnsupportedOperationException.class,
                () -> beforeDispatcher.dispatch(sunxinda, "北京市朝阳区建国路88号", 2.5)
        );
        // 再看一眼报错纸条，确认卡壳原因正是顺心达只认 createDelivery，听不懂咱家的 ship
        assertTrue(ex.getMessage().contains("createDelivery"));
    }

    /**
     * 【第 2 场戏 · 拆雷成功】套上“电源转接头”（SunxindaAdapter），顺心达秒变咱家标准插头！
     */
    @Test
    void after_sunxindaAdapterTranslatesCallsSeamlesslyThroughShipping() {
        // 摆好道具：新版调度员只认 Shipping；把顺心达放进 SunxindaAdapter 转接头里包起来
        OrderDispatchService dispatcher = new OrderDispatchService();
        Shipping sfShipping = new SfShipping();
        // 看左手边类型：套上转接头后，顺心达对外也是堂堂正正的 Shipping！
        Shipping sunxindaShipping = new SunxindaAdapter(new SunxindaClient());

        // 调度员用完全相同的 dispatch(...) 分别发顺丰和顺心达，根本不用关心背后谁是谁
        String sfNo = dispatcher.dispatch(sfShipping, "北京市朝阳区建国路88号", 2.5);
        String sxdNo = dispatcher.dispatch(sunxindaShipping, "北京市朝阳区建国路88号", 2.5);

        // 考官验货 1：顺丰照常返回 "SF-" 开头的单号
        assertTrue(sfNo.startsWith("SF-"));
        // 考官验货 2：顺心达通过转接头翻译完，顺利返回 "SXD-12-250"（地址 12 字、2.5×100=250）
        assertEquals("SXD-12-250", sxdNo);
    }

    /**
     * 【第 3 场戏 · 质检底线】合格的转接头绝不接受空对象，更不会悄悄吞掉顺心达原本的校验报错！
     */
    @Test
    void after_adapterRejectsNullClientAndPropagatesSdkValidation() {
        // 质检 1：如果有人往转接头里塞空气（null），构造瞬间就该报错拦住
        assertThrows(NullPointerException.class, () -> new SunxindaAdapter(null));

        // 质检 2：正常套壳后，故意传“纯空格地址”和“0 公斤重量”去挑刺
        Shipping sunxindaShipping = new SunxindaAdapter(new SunxindaClient());
        // 顺心达自己抛出的参数报错必须原样传出来，绝不能被转接头吃掉
        assertThrows(IllegalArgumentException.class, () -> sunxindaShipping.ship(" ", 1.0));
        assertThrows(IllegalArgumentException.class, () -> sunxindaShipping.ship("上海市浦东新区", 0));
    }
}
