package com.designpatterns.fromzero.labs.lab02_four_wrappers.adapter;

import com.designpatterns.fromzero.labs.lab02_four_wrappers.Shipping;

import java.util.Objects;

/**
 * 【角色自我介绍】转接头翻译官（适配器模式 Adapter）
 *
 * 四个“穿外套”模式之一——它穿外套的理由是“翻译成能用的样子”！
 * 就像出国旅游带的电源转接头：里面插着说外语的 ThirdPartyLogisticsSdk，
 * 外面露出来的却是我们系统认得的 Shipping 标准插座。
 */
public class ShippingAdapter implements Shipping {

    // 转接头里头牢牢插着的那台“外国快递工具”
    private final ThirdPartyLogisticsSdk sdk;

    public ShippingAdapter(ThirdPartyLogisticsSdk sdk) {
        // 必须真的插着第三方工具才能翻译，不能空着
        this.sdk = Objects.requireNonNull(sdk, "sdk must not be null");
    }

    @Override
    public String ship(String orderId, String address, double weightKg) {
        // 第 1 步翻译单位：我们说“多少公斤”，第三方只认“整数多少克”，乘以 1000 四舍五入
        int grams = (int) Math.round(weightKg * 1000.0);
        // 第 2 步翻译口令和顺序：把 ship(单号, 地址, 公斤) 转成 deliverPackage(地址, 克, 单号)
        return sdk.deliverPackage(address, grams, orderId);
    }
}
