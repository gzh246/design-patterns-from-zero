package com.designpatterns.fromzero.structural.p14_flyweight;

import com.designpatterns.fromzero.structural.p14_flyweight.after.DeliveryMarker;
import com.designpatterns.fromzero.structural.p14_flyweight.after.IconFactory;
import com.designpatterns.fromzero.structural.p14_flyweight.after.MarkerIcon;
import com.designpatterns.fromzero.structural.p14_flyweight.before.OrderMarker;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * 【故事剧场 · 享元模式】地图上同时画 10,000 个外卖小图标：
 * 傻傻复印 10,000 份 4KB 图片撑爆内存 vs 放进公共储物柜只存 5 份共享！两场大戏直接看铁证！
 */
class FlyweightPatternTest {

    // 全城外卖地图来来回回就只有这 5 种订单状态图标（取餐中、配送中、已到达、已完成、已延误）
    private static final String[] ICON_TYPES = {
            "PICKING_UP", "DELIVERING", "ARRIVED", "COMPLETED", "DELAYED"
    };

    /**
     * 【第 1 场戏 · 事故现场】不用公共储物柜，10,000 个订单居然复印出 10,000 份 4KB 大图片！
     */
    @Test
    void before_creatingTenThousandMarkersAllocatesTenThousandIconPayloads() {
        // 【辅助代码，先不用细看】按内存里的真实对象地址去重，数一数到底造了几份 4KB 图片数组
        int markerCount = 10_000;
        List<OrderMarker> markers = new ArrayList<>(markerCount);
        Set<byte[]> distinctImageArrays = Collections.newSetFromMap(new IdentityHashMap<>());

        // 轮流用 5 种状态造出 10,000 个胖子点位，把每个点位揣着的图片数组都丢进“查重计数器”
        for (int i = 0; i < markerCount; i++) {
            String type = ICON_TYPES[i % ICON_TYPES.length];
            OrderMarker marker = new OrderMarker(39.90 + i * 0.0001, 116.40 + i * 0.0001, type);
            markers.add(marker);
            distinctImageArrays.add(marker.getIconImage());
        }

        // 考官验收惨状 1：确实造了 10,000 个订单点位
        assertEquals(10_000, markers.size());
        // 考官验收惨状 2：全城明明只有 5 种图标，内存里却白白多出 10,000 份独立 4KB 数组（暴殄天物！）
        assertEquals(10_000, distinctImageArrays.size());
        // 考官验收惨状 3：第 0 号和第 5 号订单都是 PICKING_UP，但 assertNotSame 证明它俩手里的图片不是同一份！
        assertNotSame(markers.get(0).getIconImage(), markers.get(5).getIconImage());
    }

    /**
     * 【第 2 场戏 · 公共储物柜奇迹】图标进享元池只存 5 份，坐标画图时临时传进来，既省内存又不串台！
     */
    @Test
    void after_iconFactorySharesFiveIntrinsicIconsAcrossTenThousandMarkers() {
        // 【辅助代码，先不用细看】同样按内存真实地址去重，数一数到底造了几个共享图标对象
        int markerCount = 10_000;
        List<DeliveryMarker> markers = new ArrayList<>(markerCount);
        Set<MarkerIcon> uniqueFlyweightIcons = Collections.newSetFromMap(new IdentityHashMap<>());

        // 循环造 10,000 个超轻量点位：图标统一从 IconFactory 公共储物柜借，自己只留独有的经纬度坐标
        for (int i = 0; i < markerCount; i++) {
            String type = ICON_TYPES[i % ICON_TYPES.length];
            // 关键：不是 new MarkerIcon(type)，而是找储物柜管理员借！
            MarkerIcon sharedIcon = IconFactory.getIcon(type);
            DeliveryMarker marker = new DeliveryMarker(39.90 + i * 0.0001, 116.40 + i * 0.0001, sharedIcon);
            markers.add(marker);
            uniqueFlyweightIcons.add(marker.icon());
        }

        // 考官验收 1（狂省内存）：10,000 个点位在内存中总共只共享了 5 个 MarkerIcon，立省 2000 倍！
        assertEquals(10_000, markers.size());
        assertEquals(5, uniqueFlyweightIcons.size());

        // 考官验收 2（查门牌号 assertSame）：每隔 5 个就是同一种状态，核对它们指向的都是内存里完完全全同一个对象（==）！
        for (int offset = 0; offset < ICON_TYPES.length; offset++) {
            MarkerIcon first = markers.get(offset).icon();
            for (int i = offset; i < markerCount; i += ICON_TYPES.length) {
                // assertSame 比 assertEquals 更严：要求必须就是内存里的“同一件真品”，绝不是复印件！
                assertSame(first, markers.get(i).icon());
            }
        }

        // 考官验收 3（共享绝不串台）：第 0 号和第 5 号订单共用同一个 PICKING_UP 图标，
        // 画图时临时传入各自的经纬度，渲染出的两个坐标丝毫不打架！
        assertEquals("DRAW[PICKING_UP]@(39.9000,116.4000)", markers.get(0).render());
        assertEquals("DRAW[PICKING_UP]@(39.9005,116.4005)", markers.get(5).render());
    }
}
