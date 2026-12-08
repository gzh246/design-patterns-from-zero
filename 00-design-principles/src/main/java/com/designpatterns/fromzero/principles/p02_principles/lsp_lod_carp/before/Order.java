package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before;

import java.util.ArrayList;
import java.util.List;

/**
 * 【反面教材】把内部家底全敞开，逼着外人跨好几层去翻自己口袋（违反迪米特法则）。
 * 这个老版订单犯了两个大忌：
 * 1. 不自己回答“寄到哪个城市”，逼着外人顺着 订单 -> 用户 -> 地址 -> 城市 连翻四层口袋；
 * 2. 直接把装商品的原始小本本（ArrayList）递给外人，别人拿到后一调 clear() 就能把你的订单清空！
 */
public class Order {

    // 城市小卡片（record 就是塑封数据卡片，只装城市名，装好后不能乱改）
    public record City(String name) {
        public String getName() {
            return name;
        }
    }

    // 地址小卡片（里面裹着一张城市小卡片）
    public record Address(City city) {
        public City getCity() {
            return city;
        }
    }

    // 用户小卡片（里面裹着一张地址小卡片）
    public record User(Address address) {
        public Address getAddress() {
            return address;
        }
    }

    // 下单人信息（final 贴了封条，订单生成后不能换成别的用户）
    private final User user;
    // 订单里的商品清单原件（可增可删的普通 ArrayList）
    private final List<String> items = new ArrayList<>();

    // 构造方法：创建订单时记录下单人，并把一开始买的商品全部抄进清单里
    public Order(User user, List<String> initialItems) {
        this.user = user;
        this.items.addAll(initialItems);
    }

    // 【敞开家底 1】把内部 User 直接交出去，等于逼着外面的人一路顺藤摸瓜翻四层口袋
    public User getUser() {
        return user;
    }

    // 【敞开家底 2 / 爆雷行】直接把内部可修改的 ArrayList 原件递给外人！
    // 外人只要拿去调一句 order.getItems().clear()，这笔订单里的所有商品就会瞬间被清空！
    public List<String> getItems() {
        return items;
    }
}
