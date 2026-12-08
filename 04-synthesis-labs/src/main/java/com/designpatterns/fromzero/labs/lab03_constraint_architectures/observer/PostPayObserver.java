package com.designpatterns.fromzero.labs.lab03_constraint_architectures.observer;

import com.designpatterns.fromzero.labs.lab03_constraint_architectures.PostPayTaskState;

/**
 * 【角色自我介绍】听大喇叭广播的“小帮手统一报名表”（观察者接口）
 *
 * 只要谁想在“大喇叭喊出付款成功”时跟着去干活（扣库存、发通知、加积分、记账），
 * 填好这张表（报出名字 + 写明听见广播后做什么）就能订阅大喇叭，彼此互不打扰。
 */
public interface PostPayObserver {

    // 报出自己是哪一位小帮手（万一干活摔跤了，好在出错小本本上记清楚是谁）
    String name();

    // 一旦听见大喇叭广播“付款成功啦”，这位小帮手立刻要干的活
    void onPaymentSucceeded(PostPayTaskState state);
}
