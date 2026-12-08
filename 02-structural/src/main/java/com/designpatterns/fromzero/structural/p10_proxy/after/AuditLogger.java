package com.designpatterns.fromzero.structural.p10_proxy.after;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 【角色自我介绍 · 代理模式配件】嗨，我是小区门卫亭桌上那本“访客登记本”（审计日志器）！
 * 不管来访的人最后是被保安放行了（ALLOWED），还是因为没通行证被拦在门外（DENIED），
 * 保安都会一笔不漏地写到我这本账上：谁来的、想找哪位业主干啥、结果放没放行——方便老板事后查监控！
 */
public class AuditLogger {
    private final List<String> logs = new ArrayList<>();

    // 记一笔访客账：谁来的、干什么、放行还是被拦
    public void record(String actor, String targetMethod, String detail) {
        logs.add("[" + actor + "] " + targetMethod + " -> " + detail);
    }

    // 【辅助代码，先不用细看】返回只读记录列表，防止外面直接篡改账本
    public List<String> getLogs() {
        return Collections.unmodifiableList(logs);
    }
}
