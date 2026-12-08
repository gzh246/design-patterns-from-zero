package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after;

/**
 * 【清爽版用户查询工人】用“手里拿着一个小助手（组合）”代替“硬生生继承（extends）”（合成复用原则）。
 * 它不再继承 BaseDao，而是手里握着一个按合同聘请的 ConnectionProvider 小助手：
 * 既拿到了连接，身上又干干净净没有危险的 resetConnectionPool() 按钮，写测试时还能一秒换成假助手！
 */
public class UserDao {

    // 【组合的核心】手里请了一个符合 ConnectionProvider 合同的小助手；final 贴封条，配好后不乱换
    private final ConnectionProvider provider;

    // 构造方法：谁想用 UserDao，就在外面把选好的小助手（生产连接池或测试 Lambda）递进来
    public UserDao(ConnectionProvider provider) {
        this.provider = provider;
    }

    // 根据用户编号（id）查用户名：只干自己该干的活
    public String findUsernameById(long id) {
        // 礼貌地请手头的小助手递一条连接过来，完全不操心连接池内部怎么管理
        String conn = provider.getConnection();
        // 用拿到的连接查出对应用户并返回
        return conn + ":user-" + id;
    }
}
