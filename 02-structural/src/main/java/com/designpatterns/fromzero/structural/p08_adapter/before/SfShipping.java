package com.designpatterns.fromzero.structural.p08_adapter.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是顺丰快递小哥，咱公司的老熟人！
 * 我天生就是按照咱家“中国标准插头”（Shipping 接口）造出来的，
 * 所以不用任何转接头，直接一插就能通电发货，配合得严丝合缝。
 */
public class SfShipping implements Shipping {
    @Override
    public String ship(String address, double weight) {
        // 按顺丰规则拼出一个以 "SF-" 开头的模拟快递单号：地址算个编号 + 重量乘以 10 四舍五入
        // 因为返回值本来就是纯文字单号，咱家调度员拿到就能直接用
        return "SF-" + Math.abs(address.hashCode() % 10000) + "-" + Math.round(weight * 10);
    }
}
