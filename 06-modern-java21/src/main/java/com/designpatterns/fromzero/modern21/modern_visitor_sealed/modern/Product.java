package com.designpatterns.fromzero.modern21.modern_visitor_sealed.modern;

/**
 * 【新写法：Java 17 sealed interface ... permits ...（密封接口）】
 *
 * 给 10 岁孩子的大白话解释：
 * - sealed interface Product permits Physical, Virtual, Service 是什么意思？
 *       它就像“给合同门口挂把铁锁”，白纸黑字写死：全天下只允许 Physical、Virtual、Service
 *       这 3 个类签字加入商品大家庭；外人想偷偷混进来第 4 种商品，编译器立刻亮红灯拦下！
 * - 挂这把铁锁有什么神奇用处？因为编译器心里 100% 清楚商品一共有哪 3 种，
 *       旁边 ProductOperations 里的 switch 就能彻底告别传统访问者绕晕人的
 *       accept(visitor) -> visitor.visitXxx(this) 接力传球，而且漏写任何一种都会自动报警！
 */
public sealed interface Product permits Physical, Virtual, Service {
    // 每种商品都必须提供自己的商品编号（小卡片 record 里定义了同名字段就自动满足这条规定）
    String sku();
}
