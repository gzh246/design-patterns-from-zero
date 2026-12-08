package com.designpatterns.fromzero.labs.lab03_constraint_architectures.pipeline;

/**
 * 【角色自我介绍】工厂流水线上的一个“加工工位”（管道阶段接口）
 *
 * 想象饼干工厂的传送带：每个工位从传送带上接过装着半成品的“托盘”（SettlementContext），
 * 往上多加工一步，再把托盘稳稳放回传送带传给下一站！
 */
public interface PipelineStage {

    // 报出这个工位的名字，方便传送带记录“托盘刚刚经过了哪几站”
    String name();

    // 接过上一站传来的托盘，加工完自己的这一步后，把托盘递给下一站
    SettlementContext process(SettlementContext context);
}
