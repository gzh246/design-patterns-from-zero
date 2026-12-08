package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.before;

/**
 * 【被乱认当爸爸的基础工具类】能用“手里拿个小助手”解决的事，却硬生生去继承它。
 * 这个类本来只管“拿数据库连接”和“重置整个连接池”，结果很多查库的业务类为了省事拿连接，
 * 直接用 extends 继承它，顺手把危险的“重置连接池”按钮也全背到了自己身上！
 */
public class BaseDao {

    // 记录整个连接池一共被粗暴重置了多少次
    private int poolResetCount = 0;

    // 借一条数据库连接（protected 表示自己和继承它的子类都能直接调）
    protected String acquireConnection() {
        // 写死返回静态连接池的名字，子类想在单元测试里换个假连接都很费劲
        return "STATIC_POOL_CONN";
    }

    // 【危险的底层按钮】重置整个连接池！如果业务类继承了它，外人就能在普通查用户对象上误按这个危险按钮
    public void resetConnectionPool() {
        poolResetCount++;
    }

    public int getPoolResetCount() {
        return poolResetCount;
    }
}
