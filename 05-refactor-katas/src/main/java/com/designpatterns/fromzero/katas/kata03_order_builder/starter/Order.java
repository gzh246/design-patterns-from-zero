package com.designpatterns.fromzero.katas.kata03_order_builder.starter;

/**
 * 【第 3 关练手场 · “满身隐患”的电商订单（请在这里动手重构）】
 * 你好呀！我是一张网购订单，身上背着整整 10 个信息格子。但我现在有三大“坏味道”等你来治病：
 * 1. 我对外敞开着一个 10 个参数的“超长望远镜构造器”——就像一口气往别人怀里塞 10 个没贴标签的盒子，
 *    同类型的数字或 true/false 特别容易拿反！
 * 2. 我的 Builder（装配工）只是个偷懒的空壳，居然把“礼物包装”和“加急快递”两个开关传反了！
 * 3. 下单前我完全不做安检：没填收货地址、买了 0 件、折扣比总价还大算出负数，居然都能顺利造出“幽灵订单”！
 */
public class Order {

    // ===== 订单身上的 10 个正式档案格（全部用 final 锁死，下好单后不能乱改）=====
    // 订单唯一编号（必填，比如 "ORD-301"）
    private final String orderId;
    // 下单顾客的用户 ID（必填，比如 "USR-88"）
    private final String userId;
    // 买的是哪款商品的货号（必填）
    private final String skuId;
    // 买了多少件（必须大于 0，买 0 件或 -1 件可不行！）
    private final int quantity;
    // 每件商品的单价（单位：分！比如 29900 分 = 299.00 元，用整数“分”算钱能避开小数误差）
    private final long unitPriceCents;
    // 优惠减免的金额（单位：分，不能是负数，也不能超过商品总价）
    private final long discountCents;
    // 快递小哥要送货上门的收货地址（必填，光敲空格可不算填地址哦）
    private final String shippingAddress;
    // 可选的优惠券码（没用券时默认为空字符串 ""）
    private final String couponCode;
    // 开关 1：是否需要精美礼物包装（true 要 / false 不要）
    private final boolean giftWrap;
    // 开关 2：是否需要加急优先发货（true 要 / false 不要）
    private final boolean priorityDelivery;

    // TODO [给你的小线索]: 看看下面这个排了 10 行的 public 构造器！
    // 外面任何人调用 new Order(..., true, false) 时，根本分不清倒数两个布尔值谁是礼物包装、谁是加急发货！
    // 更糟的是，前面三个 String（orderId/userId/skuId）和两个 long（unitPriceCents/discountCents）类型一模一样，
    // 哪怕写反了，Java 编译器也不会报错，等到上线出资损事故才追悔莫及！
    // 想想看：如果把这个大门改成 private，而且参数直接收一个 Builder，是不是就能彻底封死“靠猜顺序传参”的隐患？
    public Order(String orderId,
                 String userId,
                 String skuId,
                 int quantity,
                 long unitPriceCents,
                 long discountCents,
                 String shippingAddress,
                 String couponCode,
                 boolean giftWrap,
                 boolean priorityDelivery) {
        // 把传进来的 10 个位置参数一个个存进订单的 final 格子里（注意：现在没有任何合法性检查！）
        this.orderId = orderId;
        this.userId = userId;
        this.skuId = skuId;
        this.quantity = quantity;
        this.unitPriceCents = unitPriceCents;
        this.discountCents = discountCents;
        this.shippingAddress = shippingAddress;
        this.couponCode = couponCode;
        // 看清楚最后两个参数的形参顺序：第 9 个是 giftWrap，第 10 个是 priorityDelivery！
        this.giftWrap = giftWrap;
        this.priorityDelivery = priorityDelivery;
    }

    // 对外提供的小入口（static 静态方法，直接写 Order.builder() 就能拿到装配工草稿板）
    public static Builder builder() {
        return new Builder();
    }

    // ===== 只读查看窗口（只有 get/is，方便外面查看订单里的每一项信息）=====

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

    // 计算这笔订单最终要付多少钱（分）= 件数 × 单价 - 优惠
    // TODO [给你的小线索]: 1）普通乘法如果遇到超大件数和单价可能会溢出，试试 Math.multiplyExact；
    // TODO [给你的小线索]: 2）因为现在 build() 没检查折扣 <= 总价，这里可能会算出可怕的负数应付金额！
    public long calculatePayableCents() {
        return (long) quantity * unitPriceCents - discountCents;
    }

    /**
     * 【订单装配工（草稿板，静态内部类）】
     * 你可以把它当成网购时的“购物车填单草稿纸”：每填一项都带着清楚的名字，
     * 全部填好后再按最后的 build() 按钮正式盖章生成订单！
     * 现在它的壳子已经搭好了，但核心“质检”和“按名抄录”的本领还等着你来补齐哦！
     */
    public static class Builder {
        // 下面是草稿纸上暂存的 10 个临时格子（还没正式盖章前可以随时修改）
        // 订单身份信息（必填三件套）
        private String orderId;
        private String userId;
        private String skuId;
        // 数量与钱数（都必须符合业务底线）
        private int quantity;
        private long unitPriceCents;
        private long discountCents;
        // 收货地址（必填）
        private String shippingAddress;
        // 可选字段先给一个贴心的默认值 ""，免得顾客没填优惠券时变成讨厌的 null
        private String couponCode = "";
        // 两个勾选开关（默认都是 false）
        private boolean giftWrap;
        private boolean priorityDelivery;

        // 填入订单号；末尾 return this 是把“草稿纸自己”递回去，这样外面就能像串糖葫芦一样连续点下去！
        public Builder orderId(String orderId) {
            this.orderId = orderId;
            return this;
        }

        // 填入下单用户 ID，并继续支持链式填写
        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        // 填入商品货号，并返回草稿板自己
        public Builder skuId(String skuId) {
            this.skuId = skuId;
            return this;
        }

        // 填入购买数量（记得在 build() 时检查必须 > 0）
        public Builder quantity(int quantity) {
            this.quantity = quantity;
            return this;
        }

        // 填入商品单价（单位：分，记得在 build() 时检查必须 > 0）
        public Builder unitPriceCents(long unitPriceCents) {
            this.unitPriceCents = unitPriceCents;
            return this;
        }

        // 填入优惠减免金额（单位：分，记得在 build() 时检查不能为负、也不能大于总价）
        public Builder discountCents(long discountCents) {
            this.discountCents = discountCents;
            return this;
        }

        // 填入收货地址（记得在 build() 时检查不能是 null 或纯空格）
        public Builder shippingAddress(String shippingAddress) {
            this.shippingAddress = shippingAddress;
            return this;
        }

        // TODO [给你的小线索]: 如果外面传了 null 或带前后空格的优惠券码，要不要在这里顺手规整一下（比如 null 转 "" 并 trim）？
        public Builder couponCode(String couponCode) {
            this.couponCode = couponCode;
            return this;
        }

        // 勾选是否要礼物包装（记住：顾客点了 giftWrap(true) 是想要包装盒，不是想要加急快递！）
        public Builder giftWrap(boolean giftWrap) {
            this.giftWrap = giftWrap;
            return this;
        }

        // 勾选是否要加急优先发货
        public Builder priorityDelivery(boolean priorityDelivery) {
            this.priorityDelivery = priorityDelivery;
            return this;
        }

        public Order build() {
            // 案发现场！这个“盖章出厂按钮”现在犯了两个超级典型的错误：
            // TODO [给你的小线索]: 线索 1（出厂质检完全缺席）：
            //   - 四个必填字符串（orderId、userId、skuId、shippingAddress）如果为 null 或纯空格，要抛 IllegalArgumentException；
            //   - 数量 <= 0、单价 <= 0、优惠 < 0 也要拦截；
            //   - 跨字段规则：总价 = quantity * unitPriceCents（小心乘法溢出！），优惠 discountCents 绝不能大于总价！
            // TODO [给你的小线索]: 线索 2（睁大眼睛看下面最后两行实参！）：
            //   构造器第 9 个坑要的是 giftWrap、第 10 个坑要的是 priorityDelivery，
            //   这里居然传反成了 (priorityDelivery, giftWrap)！改用按字段名拷贝的 private Order(Builder) 就能根治这种眼花事故！
            return new Order(
                    orderId,
                    userId,
                    skuId,
                    quantity,
                    unitPriceCents,
                    discountCents,
                    shippingAddress,
                    couponCode,
                    priorityDelivery,
                    giftWrap
            );
        }
    }
}
