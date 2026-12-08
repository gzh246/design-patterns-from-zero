package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【反面教材】一个类干了太多不搭嘎的活（违反单一职责原则）。
 * 这个 UserService 就像一个累成狗的全能打杂工：
 * 他既管“注册登录（账号部）”，又管“发欢迎邮件（通知部）”，还管“导出用户名单（报表部）”。
 * 结果三个部门谁要改需求，都得跑到同一个文件里动刀子，一不小心就会把别人的活改崩！
 */
public class UserService {

    // 账号小本本（Map 按用户名查密码）；final 贴封条，不准中途换成别的小本本
    private final Map<String, String> users = new HashMap<>();
    // 已发邮件记录本（List 按顺序记录每一封发出去的信）
    private final List<String> sentEmails = new ArrayList<>();

    // 注册入口：传进来用户名、密码和邮箱
    public void register(String username, String password, String email) {
        // 先检查用户名是不是空的或者全空格，胡闹的话立刻拦下来报错
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        // 【职责 1：管账号】把用户名和密码登记进账号小本本（账号团队负责这里）
        users.put(username, password);
        // 【混在一起的雷区】注册里硬塞了发邮件！以后运营改邮件文案，也得改这个管理登录注册的类
        sendEmail(email, "欢迎加入电商平台");
    }

    // 登录校验：先确认传入的密码不是空的（防止空指针崩溃），再核对小本本里存的密码一不一样
    public boolean login(String username, String password) {
        return password != null && password.equals(users.get(username));
    }

    // 【职责 2：发邮件】把收件人和内容拼成一条记录放进发信本里（本该拆给专门的邮递员去做）
    public void sendEmail(String to, String content) {
        sentEmails.add(to + ":" + content);
    }

    // 【职责 3：导报表】把小本本里所有用户名拿出来，用逗号拼成一整行文字（本该拆给专门的报表员去做）
    public String exportUserData() {
        return String.join(",", users.keySet());
    }

    // 查看发过哪些邮件：用 List.copyOf(...) 发一份“只读复印件”，防止外人涂改咱们的原件
    public List<String> getSentEmails() {
        return List.copyOf(sentEmails);
    }
}
