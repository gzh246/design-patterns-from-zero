package com.designpatterns.fromzero.behavioral.p24_visitor.after;

/**
 * 【角色自我介绍：坐在教室里的“商品小朋友”统一协议（访问者模式的元素接口）】
 * 教室里稳稳坐着三种商品（实物、虚拟、服务），每天有不同的“体检医生”（算价、算运费、对账）轮流上门检查。
 * 为什么不直接喊 visitor.visit(product)，偏要绕个弯调 product.accept(visitor)？
 * 因为大家在走廊上都穿着一样的 Product 校服，需要“两步精准配对（先按商品类型拐一次，再按操作类型拐一次）”：
 * 第 1 步先找到具体是哪类商品（accept），第 2 步商品举起名牌 this 喊医生，精准落到对应的 visit(...)！
 */
public interface Product {

    /**
     * 迎接一位上门的“体检医生”，并举起自己的名牌让医生给自己做对应的检查。
     *
     * @param visitor 上门检查的具体医生（比如算价医生或算运费医生）
     */
    void accept(ProductVisitor visitor);
}
