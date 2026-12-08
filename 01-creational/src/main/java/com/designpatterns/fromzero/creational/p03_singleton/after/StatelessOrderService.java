package com.designpatterns.fromzero.creational.p03_singleton.after;

/**
 * 【正确示范 #03下】干干净净的“无状态”单例订单服务（StatelessOrderService）。
 *
 * 用生活来打比方：
 * 吸取了前面“公共黑板串号”的教训，我们把服务台墙上的公共黑板彻底拆掉！
 * 全站依然只共用 1 个服务台（INSTANCE），但每位同学来寄快递时，
 * 都把自己的学号（userId）和单号（orderNo）写在自己手里的“私人小纸条”（方法参数和局部变量）上。
 * 多少人同时冲过来办事，各拿各的纸条，绝对不会互相擦掉对方的名字！
 */
public enum StatelessOrderService {

    // 全站唯一的无状态服务台（用单元素枚举写，天然线程安全、不存任何会变来变去的成员变量）
    INSTANCE;

    // 【拆雷核心】绝不在类里放 currentUserId 成员变量！
    // 参数和局部变量都存在每个线程自己专属的“私人小课桌”里，别人根本伸手够不到！
    public String processOrder(int userId, String orderNo, Runnable hookAfterValidation) {
        // 第 1 步：把当前客人的学号抄在自己手里的私人小纸条（局部变量）上，绝不写上公共黑板
        int localUserId = userId;
        // 第 2 步：即使测试故意在这里让你暂停、让别人先跑完一整趟，别人也碰不到你的小纸条
        if (hookAfterValidation != null) {
            hookAfterValidation.run();
        }
        // 第 3 步：照着自己手里完好无损的小纸条拼出结果，各归其主、彻底告别串号！
        return "order=" + orderNo + ",processedByUser=" + localUserId;
    }
}
