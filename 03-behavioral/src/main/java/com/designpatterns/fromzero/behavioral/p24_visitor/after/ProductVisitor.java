package com.designpatterns.fromzero.behavioral.p24_visitor.after;

/**
 * 【角色自我介绍：上门体检医生的“标准三页体检本”（访问者接口）】
 *
 * 不管将来新请来哪一位医生（算价医生、算运费医生、财务对账医生），
 * 只要挂上 ProductVisitor 的医师证，手上这本体检本就必须把三页全部填齐：
 * - 第 1 页：专门检查“实物商品”怎么算；
 * - 第 2 页：专门检查“虚拟商品”怎么算；
 * - 第 3 页：专门检查“服务商品”怎么算。
 * 这样一来，哪位粗心医生敢漏写一页，Java 编译器当场就会敲黑板报错，绝对不会像反例那样静默漏算！
 */
public interface ProductVisitor {

    /** 体检本第 1 页：专门接待“实物商品”小朋友。 */
    void visit(PhysicalProduct product);

    /** 体检本第 2 页：专门接待“虚拟商品”小朋友。 */
    void visit(VirtualProduct product);

    /** 体检本第 3 页：专门接待“服务商品”小朋友。 */
    void visit(ServiceProduct product);
}
