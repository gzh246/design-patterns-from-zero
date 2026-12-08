package com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic;

/**
 * 【老写法：传统访问者（算账员）统一岗位合同】
 *
 * 给 10 岁孩子打个比方：
 * 只要你想对商品做一种新运算（比如算总价、算运费、打小票），就得新雇一位签了这份合同的“算账员”，
 * 并且合同里必须把全部 3 种商品的处理窗口（实体、虚拟、服务）各写一遍。
 * 麻烦的地方在于：每加一个新算账需求就要新建一个类，而且每种商品还得配合写 accept(this) 传球代码，绕来绕去特别容易头晕。
 */
public interface ClassicProductVisitor<R> {
    // 专门用来处理“实体商品”（比如要寄快递的纸质书）的算账窗口
    R visitPhysical(ClassicPhysical physical);

    // 专门用来处理“虚拟商品”（比如秒到账的电子会员卡）的算账窗口
    R visitVirtual(ClassicVirtual virtual);

    // 专门用来处理“上门服务”（比如按小时收费的安装师傅）的算账窗口
    R visitService(ClassicService service);
}
