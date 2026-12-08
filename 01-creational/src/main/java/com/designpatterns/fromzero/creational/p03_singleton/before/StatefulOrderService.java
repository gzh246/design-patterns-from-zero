package com.designpatterns.fromzero.creational.p03_singleton.before;

/**
 * 【反面教材 #03下】在单例里乱存“私人数据”的订单服务（StatefulOrderService）。
 *
 * 用生活来打比方：
 * 整个快递站只有一个公共服务台（单例），平时 Spring 框架里默认造出来的服务对象都是这种“全站唯一”。
 * 结果程序员偷懒，在服务台墙上只挂了一块“公共小黑板”（成员变量 currentUserId），
 * 谁来寄快递就把自己的学号写在这块黑板上！
 *
 * 灾难怎么发生的？
 * 同学 101 刚把“101”写上黑板，一转身去拿胶带；同学 202 立刻跑过来把黑板擦掉改成“202”。
 * 同学 101 拿完胶带回来往黑板上一瞄，就把自己的包裹寄到了“202”的名下——这就是多线程“串号”事故！
 */
public class StatefulOrderService {

    // public static final = 全班共用的唯一一份服务台，程序一启动就摆在门口（模拟 Spring 默认单例 Bean）
    public static final StatefulOrderService INSTANCE = new StatefulOrderService();

    // 【致命红线】千万别把“当前是谁在下单”这种随每次请求变化的私人信息，存到单例的成员变量（公共黑板）里！
    // 所有并发进来的线程都在读写这同一个盒子，前脚刚写进去 101，后脚就被别人覆盖成 202
    private int currentUserId;
    // 【测试辅助字段，先不用细看】仅用来在测试里把线程 1 停在半路，稳定复现串号
    private volatile Runnable beforeProcessHook;

    // private 构造方法 = 把大门锁上，外面不准随便 new 出第二个服务台
    private StatefulOrderService() {
    }

    // 处理订单的方法：看似人畜无害，其实因为读写了上面的“公共黑板”而暗藏串号大雷
    public String processOrder(int userId, String orderNo) {
        // 第 1 步（踩雷开始）：把当前客人的编号直接写进全站共用的黑板 this.currentUserId
        this.currentUserId = userId;
        // 第 2 步（演习停顿点）：测试时让线程 1 在这里发一会儿呆，好让线程 2 趁机跑进来擦黑板
        Runnable hook = beforeProcessHook;
        if (hook != null) {
            hook.run();
        }
        // 第 3 步（灾难爆发）：线程 1 回来再读黑板时，里面早就被线程 2 改成了 202，结果把 101 的单算到 202 头上！
        return "order=" + orderNo + ",processedByUser=" + this.currentUserId;
    }

    public void setBeforeProcessHook(Runnable beforeProcessHook) {
        this.beforeProcessHook = beforeProcessHook;
    }
}
