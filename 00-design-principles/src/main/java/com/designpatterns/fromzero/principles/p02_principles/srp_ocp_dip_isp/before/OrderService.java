package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before;

import java.util.List;

/**
 * 【反面教材】老板应该认“岗位合同”，却把自己和某一个具体仓库焊死了（违反依赖倒置原则）。
 * 这个高层订单管家直接在自己肚子里 new 了一个具体的 MySqlOrderDao，
 * 就像插头直接焊死在墙里：以后想换内存库、换新数据库，或者写测试换假替身，不改这里的源码根本换不掉！
 */
public class OrderService {

    // 【焊死雷区】高层业务类直接 new 具体数据库工人，外面根本没机会把别的实现递进来！
    // final 贴了封条之后更彻底：它这辈子都只能死绑 MySqlOrderDao，想做无数据库单元测试都没招
    private final MySqlOrderDao dao = new MySqlOrderDao();

    // 下单业务：把订单号交给里面焊死的 MySQL 工人去保存
    public void createOrder(String orderId) {
        dao.save(orderId);
    }

    // 查单业务：把 MySQL 工人保存过的所有订单列表原样交出去
    public List<String> listSavedOrders() {
        return dao.findAll();
    }
}
