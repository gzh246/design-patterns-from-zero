package com.designpatterns.fromzero.labs.lab02_four_wrappers.proxy;

import com.designpatterns.fromzero.labs.lab02_four_wrappers.Shipping;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 【角色自我介绍】守在发货室门口查证件的“门卫大叔”（代理模式 Proxy）
 *
 * 四个“穿外套”模式之一——它穿外套的理由是“把门守好、谁能进谁不能进我说了算”！
 *
 * 仔细看它和装饰器（穿外套加功能）的区别：
 * - 装饰器总是会往回执单上添新功能（比如 +SMS_NOTIFY）；
 * - 门卫代理完全不改回执单的内容，但手里握着生杀大权——查你没通行证就直接轰出去，
 *       放行了也会在门卫小本本上记下“谁在什么时候进过门”。
 */
public class ShippingProxy implements Shipping {

    // 门卫背后真正干发货活的“正主”（可以是标准发货，也可以是套了装饰器和适配器的组合体）
    private final Shipping target;
    // 贴在门卫室墙上的“白名单”：只有名单里的人才有资格发货
    private final Set<String> allowedOperators;
    // 现在正站在门口准备刷卡发货的人是谁
    private String currentOperator;
    // 门卫室的来访登记本：不管是放行还是拦下，统统记一笔留作证据
    private final List<String> auditLogs = new ArrayList<>();

    public ShippingProxy(Shipping target, Set<String> allowedOperators, String currentOperator) {
        // 门卫背后必须真的有发货室可守
        this.target = Objects.requireNonNull(target, "target must not be null");
        // 把白名单抄成一份不能乱改的只读名单贴在墙上
        this.allowedOperators = Set.copyOf(allowedOperators);
        this.currentOperator = currentOperator;
    }

    public void setCurrentOperator(String currentOperator) {
        this.currentOperator = currentOperator;
    }

    @Override
    public String ship(String orderId, String address, double weightKg) {
        // 第 1 步（查证件）：既没带证件，或者名字不在墙上的白名单里 -> 当场拦在门外！
        if (currentOperator == null || !allowedOperators.contains(currentOperator)) {
            // 在门卫登记本记下一笔“拒绝入内（DENY）”，然后直接报警报错，根本不让碰里面的 target
            auditLogs.add("DENY operator=" + currentOperator + " orderId=" + orderId);
            throw new SecurityException("无权操作发货: " + currentOperator);
        }
        // 第 2 步（验证通过才放行）：把请求原封不动交给里面的真正发货室去干活
        String result = target.ship(orderId, address, weightKg);
        // 第 3 步（登记放行记录）：记一笔“准许入内（ALLOW）”，并把发货回执原样递回给调用方
        auditLogs.add("ALLOW operator=" + currentOperator + " orderId=" + orderId);
        return result;
    }

    public List<String> getAuditLogs() {
        return Collections.unmodifiableList(auditLogs);
    }
}
