package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

import java.util.List;

/**
 * 【改良版订单管家】老板只认“仓库合同”，具体谁来干活由外面安排。
 * 和之前把 MySqlOrderDao 焊死在肚子里不同，这里只保留一个 OrderDao 插座：
 * 上线时插 MySQL，测代码时插内存仓库或假替身，OrderService 源码一行都不用改！
 */
public class OrderService {

    // 【解绑关键】只声明接口 OrderDao（认合同不认具体人）；final 贴封条表示开机配好仓库后不再中途乱换
    private final OrderDao dao;

    // 构造方法：别自己偷偷 new 数据库，让外面把选好的仓库从大门递进来！
    public OrderService(OrderDao dao) {
        this.dao = dao;
    }

    // 下单业务：直接喊手头配好的仓库去保存订单，压根不用关心底层是 MySQL 还是内存
    public void createOrder(String orderId) {
        dao.save(orderId);
    }

    // 查单业务：请当前配好的仓库把所有已存订单列出来
    public List<String> listSavedOrders() {
        return dao.findAll();
    }
}
