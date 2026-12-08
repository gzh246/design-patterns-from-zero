package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before;

/**
 * 【反面教材】只为借一把锤子，不该直接认五金店老板当爸爸（违反合成复用原则）。
 * UserDao 只是查用户名字的工人，根本不是什么“连接池管理员”，却用 extends（继承爸爸的本事）
 * 硬继承了 BaseDao——结果不仅把危险的 resetConnectionPool() 按钮背在了身上，还没法轻松换别的连接源！
 */
// 【滥用继承雷区】为了偷懒用一句 acquireConnection()，把爸爸 BaseDao 的公开方法全部原封不动暴露成了自己的功能
public class UserDao extends BaseDao {

    // 根据用户编号（id）查用户名
    public String findUsernameById(long id) {
        // 偷偷调用爸爸 BaseDao 留下来的借连接方法（写死了静态池，测试时换不掉）
        String conn = acquireConnection();
        // 把用到的连接名和用户编号拼起来返回，假装查出了数据库里的用户
        return conn + ":user-" + id;
    }
}
