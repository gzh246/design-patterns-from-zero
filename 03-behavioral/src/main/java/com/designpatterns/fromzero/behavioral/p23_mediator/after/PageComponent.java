package com.designpatterns.fromzero.behavioral.p23_mediator.after;

import java.util.Objects;

/**
 * 【角色自我介绍：所有页面控件同学的“共同父类”（大家遵守的班规模板）】
 *
 * 这个抽象父类给 6 个控件同学定了统一的规矩：
 * - 每个同学兜里只存一张电话条——那就是班长（Mediator）的号码，绝对不存其他同学的号码；
 * - 自己一旦发生变动，只管按 notifyChanged() 给班长打一通报告电话，剩下的联动顺序全听班长指挥。
 */
public abstract class PageComponent {

    /** 同学兜里揣着的班长联系方式，等班长上任时会由班长亲手塞进来。 */
    protected Mediator mediator;

    /**
     * 班长出生后把自己的联系方式塞进每个同学兜里（因为先造控件、后造班长，所以用这个方法绑定）。
     */
    public void setMediator(Mediator mediator) {
        this.mediator = Objects.requireNonNull(mediator, "mediator must not be null");
    }

    /**
     * 【举手向班长打报告】
     *
     * 控件同学自己状态一变，就调这个方法给班长发消息：mediator.changed(this)。
     * 括号里的 this 就像大喊一声“报告班长，是我（地址/优惠券）变了！”，
     * 至于接下来该先算运费还是先算总价，控件自己不用操心，全交给班长统一调度！
     */
    protected void notifyChanged() {
        // 如果班长已经把号码塞进来了，就立刻打电话报告；如果还没归队就先安静待着
        if (mediator != null) {
            mediator.changed(this);
        }
    }
}
