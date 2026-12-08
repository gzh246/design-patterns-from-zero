package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

import java.util.List;

/**
 * 【订单仓库统一合同】高层老板只认插座规格，不和某一个具体仓库焊死（依赖倒置原则）。
 * 这份 interface（合同）规定：不管你是 MySQL 真仓库、内存小仓库，还是测试用的假仓库，
 * 只要会“存订单”和“查全部订单”这两件事，就能直接插到 OrderService 上替它干活！
 */
public interface OrderDao {

    // 合同条款 1：把一笔订单号存进仓库
    void save(String orderId);

    // 合同条款 2：把仓库里目前保存的所有订单号全部查出来
    List<String> findAll();
}
