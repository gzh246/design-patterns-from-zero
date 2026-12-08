package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after;

import java.util.ArrayList;
import java.util.List;

/**
 * 【懂规矩的新版订单】别让外人跨好几层来翻你口袋，有事直接问我！
 * 它学会了保护自己的两件家底：
 * 1. 外人想查收货城市？直接问一句 order.getShippingCity()，翻口袋和防空指针的事由订单自己包办；
 * 2. 外人想看商品清单？只发一份“只读复印件”，想加商品必须走正规大门 addItem(...)！
 */
public class Order {

    // 城市小卡片（record 是塑封数据卡片，Java 自动配好了 city.name() 读数据方法）
    public record City(String name) {}

    // 地址小卡片（里面装着城市卡片，自动配有 address.city() 方法）
    public record Address(City city) {}

    // 用户小卡片（里面装着地址卡片，自动配有 user.address() 方法）
    public record User(Address address) {}

    // 下单人信息；final 贴了封条，订单生成后不能换成别人
    private final User user;
    // 订单内部私藏的商品清单原件，严禁直接把原件递给外面乱改
    private final List<String> items = new ArrayList<>();

    // 构造方法：记录下单人，并把初始购买的商品抄进自己的私有清单里
    public Order(User user, List<String> initialItems) {
        this.user = user;
        this.items.addAll(initialItems);
    }

    // 【拆雷关键 1】对外直接提供一句话查询：调用方只跟直接朋友 Order 说话，不用认识 User/Address/City！
    public String getShippingCity() {
        // 订单自己负责逐层检查空值：哪一层没填，就礼貌给出清晰中文提示，而不是让外面莫名其妙空指针崩溃
        if (user == null || user.address() == null || user.address().city() == null) {
            throw new IllegalStateException("订单配送地址不完整");
        }
        // 三层全都齐全，安安全全地把城市名递出去
        return user.address().city().name();
    }

    // 【受控大门】外部想往订单里加商品，必须经过这个方法安检，不能乱塞空白商品名
    public void addItem(String item) {
        // 商品名是空的或者全是空格，立刻拒收报错
        if (item == null || item.isBlank()) {
            throw new IllegalArgumentException("商品名不能为空");
        }
        // 安检通过，合法加入私有商品清单
        items.add(item);
    }

    // 【拆雷关键 2】用 List.copyOf(...) 给外面发一份“只读复印件”：
    // 别人能看里面买了什么，但只要敢调 clear() 或 add() 偷偷涂改，立刻抛异常把坏手拦住！
    public List<String> getItems() {
        return List.copyOf(items);
    }
}
