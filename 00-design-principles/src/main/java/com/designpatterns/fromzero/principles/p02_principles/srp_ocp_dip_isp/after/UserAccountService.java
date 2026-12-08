package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 【专职账号管家】一个人只干好一件事（单一职责原则）。
 * 它只专心管“注册”和“登录核对密码”，发邮件、导报表全都踢出去让别人管！
 * 以后只要邮件模板或者导出表格改了，这个账号类一行都不用动，登录系统稳如泰山。
 */
public class UserAccountService {

    // 账号通讯录（Map 就像一本按用户名查密码的小本本）；final 贴了封条，不准中途换掉这本通讯录
    private final Map<String, String> users = new HashMap<>();

    // 注册新用户：只把账号密码记下来，不再越权去发什么欢迎邮件
    public void register(String username, String password) {
        // 先检查用户名是不是空着或者只敲了空格，胡闹的话立刻报错拦下来
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        // 登记到账号小本本里：名字 -> 密码
        users.put(username, password);
    }

    // 登录校验：先确保传进来的密码不是 null（防止程序崩掉），再跟小本本里存的原密码比对一不一样
    public boolean login(String username, String password) {
        return password != null && password.equals(users.get(username));
    }

    // 给报表员提供已注册用户名清单：Set.copyOf(...) 相当于发一份“去重且只读的复印件”，防止别人乱改原件
    public Set<String> registeredUsernames() {
        return Set.copyOf(users.keySet());
    }
}
