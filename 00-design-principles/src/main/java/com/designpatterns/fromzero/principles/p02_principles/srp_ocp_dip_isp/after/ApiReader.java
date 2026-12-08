package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

/**
 * 【只管读 API 的小合同】大胖合同要撕成小卡片，会啥就签啥（接口隔离原则）。
 * 以前的大合同强迫大家 6 件事全包；拆小以后，这份小接口只约定“从网络 API 读数据”这一件事，
 * 不会读数据库、不会写文件的类再也不用被迫背锅了！
 */
public interface ApiReader {

    // 合同唯一要求：从网络 API 读回一段字符串数据
    String readFromApi();
}
