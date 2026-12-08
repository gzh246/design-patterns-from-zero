package com.designpatterns.fromzero.labs.lab03_constraint_architectures.observer;

import com.designpatterns.fromzero.labs.lab03_constraint_architectures.PostPayTaskState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;

/**
 * 【角色自我介绍】站在操场上喊话的“大喇叭广播站”（架构 1：观察者模式）
 *
 * 适用规矩（约束 1）：四件事各干各的、谁也不用等谁，就算有一个人摔倒了，另外三个人也要继续干完！
 *
 * 想象运动会广播站：裁判拿大喇叭一喊“付钱成功啦！”，
 * 库存、通知、积分、审计四个小帮手立刻同时朝四个方向跑出去干活。
 * 就算库存小帮手半路绊倒了，广播站只是把这件事记在出错小本本上，完全不会喊停另外三个人！
 */
public class PostPayEventBus {

    // 订阅名单：记着都有哪些小帮手竖着耳朵听大喇叭
    private final List<PostPayObserver> observers = new CopyOnWriteArrayList<>();
    // 摔跤记录本：万一哪个小帮手干活出错了，把名字和原因记这里
    private final List<String> failures = Collections.synchronizedList(new ArrayList<>());

    public void subscribe(PostPayObserver observer) {
        // 有新小帮手来报名听广播，把它写进名单里
        observers.add(observer);
    }

    public void unsubscribe(PostPayObserver observer) {
        // 小帮手不想听广播了，把它从名单里划掉
        observers.remove(observer);
    }

    /**
     * 拿起大喇叭广播“付款成功啦”，让所有小帮手在线程池里同时各自出发去干活。
     */
    public CompletableFuture<Void> publishAsync(PostPayTaskState state, Executor executor) {
        // 用来装每个小帮手的“出发回执单”，最后好知道大家都忙完了没有
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (PostPayObserver observer : observers) {
            // 关键 1（各自同时跑）：把每位小帮手单独派给线程池里的工人去跑，谁也不用傻等前面的人
            CompletableFuture<Void> f = CompletableFuture.runAsync(() -> {
                try {
                    // 小帮手听见大喇叭，开始干自己分内的活
                    observer.onPaymentSucceeded(state);
                } catch (RuntimeException ex) {
                    // 关键 2（摔倒互不影响）：把出错的异常自己吞下来记进小本本，
                    // 绝对不让一个人摔跤把另外三个正在干活的同伴一起拉下水！
                    failures.add(observer.name() + ":" + ex.getMessage());
                }
            }, executor);
            // 把这张回执单收进篮子里
            futures.add(f);
        }
        // 等所有小帮手都跑完（不管成败），方便外面的测试最后一起查验成绩单
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }

    public List<String> getFailures() {
        return List.copyOf(failures);
    }
}
