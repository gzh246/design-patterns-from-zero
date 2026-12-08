package com.designpatterns.fromzero.modern21.modern_visitor_sealed.classic;

/**
 * 【老写法：传统访问者模式的“商品总接口”】—— 请对比旁边 Java 21 的 modern.Product！
 *
 * 给 10 岁孩子的大白话解释：
 * 想象你面前摆着一个盖着盖子的商品盲盒（只知道它是 ClassicProduct，看不清里面是书、会员卡还是上门安装）。
 * 老版 Java 不会在 switch 里直接拆盲盒，为了绕开这个麻烦，只好逼着每一种商品都在自己身上开一个小窗口 accept(visitor)：
 * 先让算账员（Visitor）敲敲盲盒，盲盒自己打开后再大喊一声“我是实体书，快调用 visitPhysical(我)！”。
 * 这种来回踢一脚的“接力传球”绕来绕去特别费脑，在 Java 21 里已经被 sealed + switch 彻底淘汰啦！
 */
public interface ClassicProduct {
    // 接待算账员的窗口：不管来算价格还是算运费，都先走进商品自己的 accept，再由商品反手回传自己
    <R> R accept(ClassicProductVisitor<R> visitor);
}
