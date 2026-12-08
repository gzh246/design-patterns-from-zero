package com.designpatterns.fromzero.katas.kata03_order_builder.reference;

/**
 * 【第 3 关参考答案 · 固若金汤的电商订单（建造者模式 Builder + 不可变对象）】
 * 通关后对比看看，为什么这样写让整张订单既优雅又绝不出错：
 * 1. 所有 10 个字段全部用 private final 塑封锁死：订单一旦盖章出厂，就成了只读不可变对象，谁也篡改不了！
 * 2. 彻底删掉 10 参数公开构造器，只留一个 private Order(Builder) 后门，按字段名逐一对号入座，
 *    从根源上让“两个 boolean 或几个 long 传反”的乌龙永远消失！
 * 3. 所有单字段和跨字段质检全集中在 build() 门口，绝不允许世界里出现半成品或负金额“幽灵订单”！
 */
public class Order {

    // ===== 订单塑封区：每个字段都加 final，保证出厂后终身不可修改 =====
    // 订单唯一编号（如 "ORD-301"）
    private final String orderId;
    // 下单用户的唯一 ID（如 "USR-88"）
    private final String userId;
    // 商品货号（如 "ITEM-KEYBOARD"）
    private final String skuId;
    // 购买件数（保证 > 0）
    private final int quantity;
    // 商品单价（单位：分，用整数算钱避免浮点数精度误差，保证 > 0）
    private final long unitPriceCents;
    // 优惠减免金额（单位：分，保证 0 <= discountCents <= 商品总价）
    private final long discountCents;
    // 快递收货地址（保证非空且不只是空格）
    private final String shippingAddress;
    // 可选优惠券码（未填时统一为 ""，不会是 null）
    private final String couponCode;
    // 是否需要精美礼物包装
    private final boolean giftWrap;
    // 是否需要加急优先发货
    private final boolean priorityDelivery;

    // 为什么构造方法写成 private，而且只收一个 Builder？
    // 1) 锁死外部直接 new Order(...) 的路，强迫所有人走 Builder 质检通道；
    // 2) 里面全是“左边叫啥名，右边就抄同名字段”（builder.giftWrap -> this.giftWrap），绝不可能再把两个 boolean 写反！
    // 3) 这里的 this.xxx 表示“正在造出来的这张正式订单自己的格子”，等号右边则是“草稿板 Builder 递过来的值”。
    private Order(Builder builder) {
        // 按字段名一一抄录基础身份信息（订单号、用户 ID、商品货号）
        this.orderId = builder.orderId;
        this.userId = builder.userId;
        this.skuId = builder.skuId;
        // 按字段名抄录数量与金额（数量、单价、优惠金额）
        this.quantity = builder.quantity;
        this.unitPriceCents = builder.unitPriceCents;
        this.discountCents = builder.discountCents;
        // 按字段名抄录配送地址与优惠券码
        this.shippingAddress = builder.shippingAddress;
        this.couponCode = builder.couponCode;
        // 按字段名抄录两个容易弄混的 boolean 开关：名字对名字，永远不会张冠李戴！
        this.giftWrap = builder.giftWrap;
        this.priorityDelivery = builder.priorityDelivery;
    }

    // 唯一的公开建造入口（static 表示不需要先有 Order 对象，直接写 Order.builder() 就能领到草稿板）
    public static Builder builder() {
        return new Builder();
    }

    // ===== 只读查看窗口（只有 get/is，没有任何 set 方法，订单造好后不能再改）=====

    public String getOrderId() {
        return orderId;
    }

    public String getUserId() {
        return userId;
    }

    public String getSkuId() {
        return skuId;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getUnitPriceCents() {
        return unitPriceCents;
    }

    public long getDiscountCents() {
        return discountCents;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public boolean isGiftWrap() {
        return giftWrap;
    }

    public boolean isPriorityDelivery() {
        return priorityDelivery;
    }

    // 计算最终应付金额（分）：
    // 1) 为什么先把 int 类型的 quantity 强转成 (long)？防止大数相乘中途超出 int 上限！
    // 2) 为什么用 Math.multiplyExact 而不是普通乘号 *？它像带报警器的计算器，一旦溢出立刻报错，绝不默默算成负数！
    // 3) 因为 build() 时已经保证了 discountCents <= subtotal，所以这里减出来一定 >= 0，稳稳当当！
    public long calculatePayableCents() {
        long subtotal = Math.multiplyExact((long) quantity, unitPriceCents);
        return subtotal - discountCents;
    }

    /**
     * 【专属订单装配工（Builder，静态内部类）】
     * 为什么是 public static class？
     * - 写在 Order 里面，因为它是专门服务于 Order 的亲生助手，还能直接调用 Order 的 private 构造方法！
     * - 加上 static，表示在 Order 还没造出来之前，外面就能先单独造出一个 Builder 来填草稿！
     * 就像点奶茶时选“去冰、少糖、加珍珠”的勾选单：每一项都有清楚的方法名，填完后在 build() 一次性体检出厂！
     */
    public static class Builder {
        // 草稿板上的 10 个暂存槽位（不加 final，因为填单过程中顾客可能反悔改数字；盖章出厂后才会锁进 Order）
        // 身份三件套（订单号、顾客 ID、商品货号）
        private String orderId;
        private String userId;
        private String skuId;
        // 算钱三件套（购买件数、单价分、优惠分）
        private int quantity;
        private long unitPriceCents;
        private long discountCents;
        // 配送地址（必填）
        private String shippingAddress;
        // 贴心默认值：没填优惠券码就默认是空字符串 ""，杜绝空指针（NullPointerException）
        private String couponCode = "";
        // 增值服务双开关（默认都是 false，不勾选就不要）
        private boolean giftWrap;
        private boolean priorityDelivery;

        // 填写订单号：末尾 return this 把“草稿板自己”递回去，外面就能像串糖葫芦一样连续 .userId().skuId()！
        public Builder orderId(String orderId) {
            this.orderId = orderId;
            return this;
        }

        // 填写用户 ID，并返回当前 Builder 继续链式填写
        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        // 填写商品货号，并返回当前 Builder
        public Builder skuId(String skuId) {
            this.skuId = skuId;
            return this;
        }

        // 填写购买件数（最终会在 build() 里检查必须 > 0）
        public Builder quantity(int quantity) {
            this.quantity = quantity;
            return this;
        }

        // 填写商品单价（单位：分，最终会在 build() 里检查必须 > 0）
        public Builder unitPriceCents(long unitPriceCents) {
            this.unitPriceCents = unitPriceCents;
            return this;
        }

        // 填写优惠减免金额（单位：分，最终会在 build() 里检查 0 <= 优惠 <= 总价）
        public Builder discountCents(long discountCents) {
            this.discountCents = discountCents;
            return this;
        }

        // 填写收货地址（最终会在 build() 里检查不能为空或纯空格）
        public Builder shippingAddress(String shippingAddress) {
            this.shippingAddress = shippingAddress;
            return this;
        }

        // 填写优惠券码：贴心顺手把 null 转成 ""，并用 trim() 裁掉前后不小心多打的空格
        public Builder couponCode(String couponCode) {
            this.couponCode = couponCode == null ? "" : couponCode.trim();
            return this;
        }

        // 勾选是否要礼物包装（方法名清清楚楚，绝不会和加急发货弄混）
        public Builder giftWrap(boolean giftWrap) {
            this.giftWrap = giftWrap;
            return this;
        }

        // 勾选是否要加急发货（同样按名字填写，读代码就像读中文句子）
        public Builder priorityDelivery(boolean priorityDelivery) {
            this.priorityDelivery = priorityDelivery;
            return this;
        }

        public Order build() {
            // ===== 出厂总质检台：不通过下面全部关卡，订单绝不诞生！=====
            // 为什么把所有检查集中在 build() 而不是分散在每个 setter 里？
            // 因为像“优惠金额不能超过单价 × 数量”这种跨字段规则，必须等顾客把件数、单价、优惠全填完才能一起算！

            // 第 1 关（必填文字安检）：四个核心字符串既不能是 null，也不能是纯空格 "   "
            requireNonBlank(orderId, "订单号不能为空");
            requireNonBlank(userId, "用户ID不能为空");
            requireNonBlank(skuId, "商品SKU不能为空");
            requireNonBlank(shippingAddress, "收货地址不能为空");

            // 第 2 关（单个数字底线）：数量必须 >= 1，单价必须 >= 1 分，优惠不能是负数
            if (quantity <= 0) {
                throw new IllegalArgumentException("购买数量必须大于 0");
            }
            if (unitPriceCents <= 0) {
                throw new IllegalArgumentException("商品单价必须大于 0");
            }
            if (discountCents < 0) {
                throw new IllegalArgumentException("优惠金额不能为负数");
            }

            // 第 3 关（防天文数字溢出 + 跨字段约束）：
            // try-catch 就像“安全气囊”：先试着用 Math.multiplyExact 算总价，
            // 如果件数×单价大到撑爆 long 上限，气囊立刻接住 ArithmeticException 并转成对调用者更友好的 IllegalArgumentException！
            long subtotal;
            try {
                subtotal = Math.multiplyExact((long) quantity, unitPriceCents);
            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException("订单总价溢出", ex);
            }
            // 跨字段铁律：优惠再大也不能超过商品总价，否则应付金额会变成负数倒贴钱！
            if (discountCents > subtotal) {
                throw new IllegalArgumentException("优惠金额不能超过订单总价");
            }
            // 所有体检项目全部绿灯，把填好的草稿板 this 交给私有构造器，正式塑封成合法订单！
            return new Order(this);
        }

        // 内部复用小帮手（不用把同样的判空代码抄四遍）：
        // 只要传进来的字符串是 null 或全是空白，就立刻抛出带清晰中文提示的参数异常
        private static void requireNonBlank(String value, String message) {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(message);
            }
        }
    }
}
