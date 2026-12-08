package com.designpatterns.fromzero.principles.p02_principles.lsp_lod_carp.after;

/**
 * 【递连接小助手的统一合同】想借工具干活，手里拿着个小助手就行，别硬生生去继承。
 * 这份 interface（小合同）只约定一件事——“给我一条数据库连接”，完全不掺杂危险的重置连接池按钮，
 * 以后无论是生产真连接池，还是测试用的假替身，只要签了这份小合同就能随手替换！
 */
public interface ConnectionProvider {

    // 合同唯一要求：递回一条可用的数据库连接标识
    String getConnection();
}
