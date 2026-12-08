package com.designpatterns.fromzero.behavioral.p24_visitor.before;

/**
 * 【角色自我介绍：靠 instanceof 盲猜身份的“旧版粗心服务”（Before 反例）】
 *
 * 没有“体检医生上门”的规矩时，外面的人只能写一长串 if (item instanceof ...) 挨个猜：
 * “你是实物吗？不是的话你是虚拟吗？……”
 * 这种写法最要命的坑在于：哪天新增了第 3 种“服务商品（ServiceItem）”，
 * 或者写 if-else 时一走神漏掉了一行，Java 编译器根本不会提醒你，
 * 程序不报错、不崩溃，悄悄返回 0.0 元就把保洁服务白送给顾客了！
 */
public class NaiveProductOperationService {

    /** 旧版商品总接口（只允许实物、虚拟、服务三种实现）。 */
    public sealed interface LegacyItem permits PhysicalItem, VirtualItem, ServiceItem {
    }

    /** 旧版实物商品小卡片。 */
    public record PhysicalItem(String name, double unitPrice, double weightKg) implements LegacyItem {
    }

    /** 旧版虚拟商品小卡片。 */
    public record VirtualItem(String name, double faceValue) implements LegacyItem {
    }

    /** 旧版服务商品小卡片（马上就要在下面的算价方法里被粗心漏掉！）。 */
    public record ServiceItem(String name, double hourlyRate, int hours) implements LegacyItem {
    }

    /**
     * 旧版算价方法：靠一连串 if-else instanceof 猜类型，漏了分支编译器也管不着！
     */
    public double calcPrice(LegacyItem item) {
        // 第 1 次猜：如果是实物商品，就按单价算
        if (item instanceof PhysicalItem p) {
            return p.unitPrice();
        } else if (item instanceof VirtualItem v) {
            // 第 2 次猜：如果是虚拟商品，就按面值算
            return v.faceValue();
        }
        // 翻车事故现场！这里漏写了 ServiceItem 的判断分支，
        // 编译器既不报红线也不警告，直接静悄悄返回 0.0 元，240 元保洁服务凭空免单！
        return 0.0;
    }

    /**
     * 旧版算运费方法：同样只能写 instanceof 猜来猜去。
     */
    public double calcShipping(LegacyItem item) {
        // 只有猜中实物商品才按每公斤 5 元算运费
        if (item instanceof PhysicalItem p) {
            return p.weightKg() * 5.0;
        }
        // 其他类型默认按 0 元悄悄跳过（万一以后出现要收上门交通费的新类型也极易漏掉）
        return 0.0;
    }
}
