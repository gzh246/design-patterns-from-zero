package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

import java.util.ArrayList;
import java.util.List;

/**
 * 【专职邮递员】一个人只管一摊事，专心负责发邮件。
 * 它从原来的大杂烩 UserService 里独立出来，只专心负责“发邮件”。
 * 以后运营天天改欢迎词、加广告图、换发信渠道，只管来改这个邮递员，完全碰不到登录注册！
 */
public class EmailService {

    // 发信记录本（List 按顺序记下发过的每封邮件）；final 贴了封条，保证记录本对象不会被偷偷替换
    private final List<String> sentEmails = new ArrayList<>();

    // 给新用户发欢迎邮件：把收件人地址和欢迎词拼好，记进发信本（用内存模拟发信）
    public void sendWelcomeEmail(String to) {
        sentEmails.add(to + ":欢迎加入电商平台");
    }

    // 查看已经发过哪些邮件：用 List.copyOf(...) 发一份“只读复印件”，不让外人涂改咱们的原件
    public List<String> getSentEmails() {
        return List.copyOf(sentEmails);
    }
}
