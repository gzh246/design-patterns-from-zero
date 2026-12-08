package com.designpatterns.fromzero.structural.p10_proxy.after;

import java.util.HashSet;
import java.util.Set;

/**
 * 【角色自我介绍 · 二号楼真身业主】嗨，我是负责管用户封号的真身业主！
 * 注意看我全身上下没有一行查权限、记日志的代码——脏活累活全交给门口的动态代理保安，
 * 我只专心维护我的“小黑屋名单”（lockedUsers），业务纯粹又清爽！
 */
public class UserServiceImpl implements UserService {
    // 存放被锁定用户编号的小黑屋名单
    private final Set<String> lockedUsers = new HashSet<>();

    @Override
    public void lockUser(String userId) {
        // 能进门调用到我这里，说明保安已经确认对方是管理员了，直接把违规用户关进小黑屋
        lockedUsers.add(userId);
    }

    @Override
    public boolean isLocked(String userId) {
        return lockedUsers.contains(userId);
    }
}
