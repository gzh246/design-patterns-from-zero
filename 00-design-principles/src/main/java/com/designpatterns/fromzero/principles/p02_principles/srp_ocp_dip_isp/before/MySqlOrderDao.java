package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before;

import java.util.ArrayList;
import java.util.List;

/**
 * 【具体的 MySQL 仓库管理员】假装它是专门把订单存进 MySQL 数据库的底层工人。
 * 小提醒：为了让大家不装真数据库也能一键跑通代码，这里用内存里的 List 假装数据库，
 * 存订单时故意在前面贴上 "MYSQL:" 标签，一眼就能看出它被绑定死在 MySQL 上了。
 */
public class MySqlOrderDao {

    // 用来模拟数据库表的记录本；final 表示“贴了封条”，这张记录本不能被替换成别的
    private final List<String> persistedOrders = new ArrayList<>();

    // 存一笔订单：打上 "MYSQL:" 标记，代表“已经写进 MySQL 数据库啦”
    public void save(String orderId) {
        persistedOrders.add("MYSQL:" + orderId);
    }

    // 查询全部已存订单：用 List.copyOf(...) 发一份“只读复印件”，防止外人随便把仓库原件涂改坏
    public List<String> findAll() {
        return List.copyOf(persistedOrders);
    }
}
