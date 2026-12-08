package com.designpatterns.fromzero.structural.p10_proxy.after;

/**
 * 【角色自我介绍 · 动态代理威力试金石】嗨，我是小区二号楼的“用户管理业主接口”！
 * 我专门用来证明“静态代理太累、动态代理真香”：
 * 如果用静态代理，我来了就得再手抄一个 UserServiceProxy 保安类；
 * 可用了 JDK 动态代理，同一份“门卫守则”（AuthLogHandler）一秒就能套到我门上，一个新类都不用写！
 */
public interface UserService {
    // 敏感写操作：锁定某个用户的账号（同样必须先过保安查管理员通行证！）
    void lockUser(String userId);

    // 普通只读查询：问问这个用户现在是不是被锁住了
    boolean isLocked(String userId);
}
