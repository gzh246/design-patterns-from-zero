package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 【专职报表小助手】术业有专攻，只管导出用户名单这一件事。
 * 它不自己存用户密码，也不管发邮件，只负责把别人递过来的用户名清单整理成导出文本。
 * 以后老板想把逗号分隔（CSV）换成 Excel 或 JSON，只需要改这一个小类就行！
 */
public class UserReportService {

    // 把一堆用户名按字母顺序排好队（sorted），再用逗号连成一条长字符串（比如 "alice,bob"）
    public String exportCsv(Set<String> usernames) {
        return usernames.stream().sorted().collect(Collectors.joining(","));
    }
}
