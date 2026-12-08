package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after;

/**
 * 【连接池递连接小助手】真正干“从连接池借连接”这件活的专职工人。
 * implements ConnectionProvider 表示“签了递连接小合同”，专门配给 UserDao 当帮手用。
 */
public class PooledConnectionProvider implements ConnectionProvider {

    // 连接池名字（比如 "PRIMARY_POOL"）；final 贴了封条，建好之后不准中途改名
    private final String poolName;

    // 构造方法：告诉这个小助手你管的是哪一个名字的连接池
    public PooledConnectionProvider(String poolName) {
        this.poolName = poolName;
    }

    // 兑现小合同：从自己的连接池里拿一条连接递出去（用拼接字符串模拟连接对象）
    @Override
    public String getConnection() {
        return poolName + "_CONN";
    }
}
