package com.designpatterns.fromzero.labs.lab03_constraint_architectures.saga;

import com.designpatterns.fromzero.labs.lab03_constraint_architectures.PostPayTaskState;

/**
 * 【角色自我介绍】自带“撤回办法”的一小步（多米诺骨牌接口）
 *
 * 每一小步都必须成双成对写好两件事：
 * - 顺着做这步（execute）：比如扣库存、加积分、发通知；
 * - 后面出错时撤回这步（compensate）：比如退回库存、扣回积分、补发回退通知！
 * 小贴士：发出去的短信就像泼出去的水，收不回来，所以撤回它的方法是再补发一条“刚才那笔作废啦”的回退通知。
 */
public interface SagaStep {

    // 报出这一步的名字（比如 STOCK、POINTS、NOTIFICATION、AUDIT）
    String name();

    // 顺着做这步：把这一步该干的活干完
    void execute(PostPayTaskState state);

    // 出错时撤回这步：把刚才干完的活还原，像没发生过一样
    void compensate(PostPayTaskState state);
}
