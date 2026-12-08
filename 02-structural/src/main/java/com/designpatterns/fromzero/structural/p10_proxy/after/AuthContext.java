package com.designpatterns.fromzero.structural.p10_proxy.after;

/**
 * 【角色自我介绍 · 代理模式配件】嗨，我是小区门口的“刷卡读卡器”（认证上下文）！
 * 现在站在门卫亭前面准备敲门的是谁，全靠我手里记住的这张通行证（currentUser）。
 * 为什么不把“当前用户”写成全局静态变量？因为独立创建一个读卡器对象，每个测试互不打架、干干净净！
 */
public class AuthContext {
    // 当前站在门口的来访者通行证；为 null 表示没刷卡的陌生人
    private UserPrincipal currentUser;

    public void setCurrentUser(UserPrincipal currentUser) {
        this.currentUser = currentUser;
    }

    public UserPrincipal getCurrentUser() {
        return currentUser;
    }
}
