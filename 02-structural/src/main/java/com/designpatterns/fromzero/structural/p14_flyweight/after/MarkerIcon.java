package com.designpatterns.fromzero.structural.p14_flyweight.after;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;

/**
 * 【角色自我介绍 · 享元模式主角】嗨，我是放进公共储物柜给大家共用的“共享地图小图标”！
 * 享元模式的秘密就一刀——把“不变的”和“会变的”彻底切开：
 * 1. 大家一样的 4KB 图案和类型：放我身上共享，而且锁死不能修改，免得改一处全城地图乱套；
 * 2. 每个订单独有的经纬度坐标：绝不存我身上，每次画图时临时传进 draw(lat, lng)，用完就走绝不串台！
 */
public final class MarkerIcon {
    // 模拟每张图标图片占用 4KB；现在每种图标全内存只占这 1 份！
    private static final int SIMULATED_ICON_BYTES = 4096;

    // 共享部分：同类型订单共用的图案名称与图片数据，创建后永不修改
    private final String type;
    private final byte[] image;

    // 刻意不写 public：把造图标的大门锁起来，逼着外人统一去公共储物柜 IconFactory.getIcon(...) 领，防止绕开共享
    MarkerIcon(String type) {
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.image = loadIconImage(type);
    }

    // 【辅助代码，先不用细看】模拟加载 4KB 图标字节数据（同一种图标只会跑这一次）
    private static byte[] loadIconImage(String type) {
        byte[] payload = new byte[SIMULATED_ICON_BYTES];
        byte[] header = type.getBytes(StandardCharsets.UTF_8);
        Arrays.fill(payload, (byte) 1);
        System.arraycopy(header, 0, payload, 0, Math.min(header.length, payload.length));
        return payload;
    }

    public String getType() {
        return type;
    }

    // 只返回大小，不把内部数组交出去给外人偷改
    public int getImageByteSize() {
        return image.length;
    }

    /**
     * 画图时把当前订单独有的经纬度 (lat, lng) 临时传进来：
     * 拿我身上不变的图案 + 你临时递过来的坐标画出这一帧，画完不留痕迹，1 万个订单共享绝不打架！
     */
    public String draw(double lat, double lng) {
        return "DRAW[" + type + "]@(" + String.format(Locale.ROOT, "%.4f", lat) + "," + String.format(Locale.ROOT, "%.4f", lng) + ")";
    }
}
