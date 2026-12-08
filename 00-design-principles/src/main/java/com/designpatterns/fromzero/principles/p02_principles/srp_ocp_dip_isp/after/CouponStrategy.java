package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

/**
 * 【优惠券统一合同】加新功能靠“加新积木”，不用拆改老代码。
 * interface（接口）就是一份只有 1 条规矩的小合同：不管你是打折券、立减券还是新出的满减券，
 * 只要签了这份合同、告诉我“原价变成多少钱”，收银算价台立刻就能认得你！
 */
public interface CouponStrategy {

    // 合同唯一要求：接过商品原价（amount），算出用完这张券后的折后价交回来
    double calculate(double amount);
}
