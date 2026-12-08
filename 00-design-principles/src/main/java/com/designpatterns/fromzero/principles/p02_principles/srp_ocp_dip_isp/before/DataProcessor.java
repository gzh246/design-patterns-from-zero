package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before;

/**
 * 【反面教材】逼人签一份什么都包的“大胖合同”，而不是拆成小卡片按需签（违反接口隔离原则）。
 * 这份 interface（统一合同）太贪心了，把读数据库、读文件、读接口、加工、写文件、写数据库 6 件事全塞进一张纸！
 * 结果谁只要想干其中 1 件事，都得被迫把另外 5 件根本不会干的活也一并签下来。
 */
public interface DataProcessor {

    // 合同条款 1：从数据库里读数据
    void readFromDb();

    // 合同条款 2：从硬盘文件里读数据
    void readFromFile();

    // 合同条款 3：从网络 API 接口里读数据
    String readFromApi();

    // 合同条款 4：把读进来的数据加工处理一下
    String process(String input);

    // 合同条款 5：把处理完的数据写进硬盘文件
    void writeToFile(String data);

    // 合同条款 6：把处理完的数据写进数据库
    void writeToDb(String data);
}
