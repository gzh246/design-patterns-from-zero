package com.designpatterns.fromzero.structural.p14_flyweight.before;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是地图上笨重无比的“胖子订单小图标”！
 * 全城 10,000 个外卖订单其实一共就 5 种图标图案，可我傻傻地把“每个订单独有的坐标”和“大家都一样的 4KB 大图标”焊死在了一起：
 * 每多 1 个订单就重新复印一份 4KB 图片，10,000 个订单白白复印 10,000 份，直接把电脑内存吃爆！
 */
public class OrderMarker {
    private static final int SIMULATED_ICON_BYTES = 4096;

    // 每个订单独有的坐标（1 万个订单各不相同）
    private final double lat;
    private final double lng;
    // 图标种类和 4KB 图片数据——全城明明只有 5 种图，却被焊死在这里重复拷贝 1 万份！
    private final String iconType;
    private final byte[] iconImage;

    // 事故现场：每 new 一个订单点位，都会重新开辟一块全新的 4KB 内存来复印同一张图！
    public OrderMarker(double lat, double lng, String iconType) {
        this.lat = lat;
        this.lng = lng;
        this.iconType = iconType;
        // 罪魁祸首：明明隔壁订单已经画过同款图标了，这里偏要再复印一张全新的 4KB 图片！
        this.iconImage = loadIconImage(iconType);
    }

    // 【辅助代码，先不用细看】模拟生成一块 4KB 图标字节数据
    private static byte[] loadIconImage(String iconType) {
        byte[] payload = new byte[SIMULATED_ICON_BYTES];
        byte[] header = iconType.getBytes(StandardCharsets.UTF_8);
        Arrays.fill(payload, (byte) 1);
        System.arraycopy(header, 0, payload, 0, Math.min(header.length, payload.length));
        return payload;
    }

    public double getLat() {
        return lat;
    }

    public double getLng() {
        return lng;
    }

    public String getIconType() {
        return iconType;
    }

    public byte[] getIconImage() {
        return iconImage;
    }
}
