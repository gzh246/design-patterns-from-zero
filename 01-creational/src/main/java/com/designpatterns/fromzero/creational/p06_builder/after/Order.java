package com.designpatterns.fromzero.creational.p06_builder.after;

import java.util.List;

/**
 * 【正确示范 #06】建造者模式（Builder）打造的“防串位、带质检、盖章封口”订单（Order）。
 *
 * 用生活来打比方：
 * 建造者模式就像去高级奶茶店点单——把“点单草稿纸（Builder）”和“封口好的成品奶茶（Order）”彻底分开！
 * 1. 按名字点单，绝不传反：在草稿纸上写 .productId(90012).stock(5).quantity(3)，每一项清清楚楚，绝不可能把商品编号当成库存；
 * 2. build() 统一质检关：草稿写完点一下 build()，质检员统一检查必填项、库存防超卖、开票抬头，少一项错一项直接拒做；
 * 3. 出厂盖章封口（全 final 不可改）：通过质检造出来的 Order 成品所有字段焊死不可修改，连商品列表都用 List.copyOf 塑封，谁也偷塞不了赠品！
 */
// final class = 成品订单类不准被随便继承改装
public final class Order {

    // ==================== 【拆雷关键 1：成品彻底不可变！】 ====================
    // 下面全部 16 个字段都标了 private final，且一个 setter 都不留！
    // 只要通过 build() 质检出厂，整张订单就像盖了火漆印章一样永久锁死，任何下游代码都篡改不了！
    // 1. 商品唯一编号（必须 > 0）
    private final int productId;
    // 2. 下单时核验过的仓库库存数量（不能为负数）
    private final int stock;
    // 3. 客人本次购买件数（必须 > 0 且不能超过库存）
    private final int quantity;
    // 4. 收货人姓名
    private final String buyerName;
    // 5. 收货人联系电话
    private final String phone;
    // 6. 收货人详细地址
    private final String address;
    // 7. 塑封锁死的只读商品编码列表（谁也偷塞不了赠品）
    private final List<String> items;
    // 8. 快递配送方式（默认 "STANDARD" 普通快递）
    private final String shipMethod;
    // 9. 优惠券编号（0 表示没用优惠券）
    private final long couponId;
    // 10. 优惠券减免金额（不能为负数）
    private final double discountAmount;
    // 11. 快递运费金额（不能为负数）
    private final double shippingFee;
    // 12. 买家备注留言
    private final String remark;
    // 13. 是否加急发货开关
    private final boolean urgent;
    // 14. 是否需要开发票开关
    private final boolean needInvoice;
    // 15. 是否需要礼品包装开关
    private final boolean gift;
    // 16. 发票抬头（勾选了需要开票时必填）
    private final String invoiceTitle;

    // private 构造方法 = 把大门锁上！不准外面绕过 Builder 的质检关直接 new Order(...)
    // 只有下面合格通过质检的 Builder.build() 才能敲开这扇门，把草稿纸上的内容逐项抄成正式成品！
    private Order(Builder builder) {
        // 第 1 步：把草稿纸上的商品编号、库存、购买数量抄进封口成品
        this.productId = builder.productId;
        this.stock = builder.stock;
        this.quantity = builder.quantity;
        // 第 2 步：抄录收货人三要素（姓名、电话、地址）
        this.buyerName = builder.buyerName;
        this.phone = builder.phone;
        this.address = builder.address;
        // 第 3 步（防偷改必杀技）：List.copyOf(...) = 把外面传进来的清单重抄一份并塑封锁死！
        // 就算调用方事后修改原来的 sourceItems，或者想调 order.getItems().add(...) 偷塞赠品，统统无效或直接报错！
        this.items = List.copyOf(builder.items);
        // 第 4 步：抄录配送方式、优惠券与费用明细
        this.shipMethod = builder.shipMethod;
        this.couponId = builder.couponId;
        this.discountAmount = builder.discountAmount;
        this.shippingFee = builder.shippingFee;
        // 第 5 步：抄录备注、加急/开票/礼盒开关以及发票抬头，至此成品盖章定型！
        this.remark = builder.remark;
        this.urgent = builder.urgent;
        this.needInvoice = builder.needInvoice;
        this.gift = builder.gift;
        this.invoiceTitle = builder.invoiceTitle;
    }

    // static 入口 = 不用先 new 什么，直接喊 Order.builder() 就能领一张崭新的“点单草稿纸”！
    public static Builder builder() {
        return new Builder();
    }

    // ==================== 成品只读查询窗口（不留任何 setter，只许看不许改） ====================
    public int getProductId() {
        return productId;
    }

    public int getStock() {
        return stock;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public List<String> getItems() {
        return items;
    }

    public String getShipMethod() {
        return shipMethod;
    }

    public long getCouponId() {
        return couponId;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getShippingFee() {
        return shippingFee;
    }

    public String getRemark() {
        return remark;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public boolean isNeedInvoice() {
        return needInvoice;
    }

    public boolean isGift() {
        return gift;
    }

    public String getInvoiceTitle() {
        return invoiceTitle;
    }

    // ==================== 【拆雷关键 2：点单草稿纸 Builder】 ====================
    // 像点奶茶的小纸条一样，允许你按清楚的中文/英文名字一项一项慢慢勾选，顺序随便排；
    // 选填项还贴心帮你预设了默认值（比如默认买 1 件、默认普通快递 STANDARD、默认不加急），不用每次都手填 16 项！
    public static final class Builder {
        // 必填项草稿格（初始为空/0，如果不填在 build() 质检时会被拦下）
        private int productId;
        private int stock;
        // 贴心默认值：没写买几件时默认买 1 件
        private int quantity = 1;
        private String buyerName;
        private String phone;
        private String address;
        private List<String> items;
        // 下面全是选填项草稿格（都提前给好了合理默认值，点单时不用每次都手填 16 项！）
        // 默认普通快递
        private String shipMethod = "STANDARD";
        // 默认没用优惠券
        private long couponId = 0L;
        // 默认优惠 0 元
        private double discountAmount = 0.0;
        // 默认免运费
        private double shippingFee = 0.0;
        // 默认无备注
        private String remark = "";
        // 默认不加急发货
        private boolean urgent = false;
        // 默认不需要开发票
        private boolean needInvoice = false;
        // 默认不礼品包装
        private boolean gift = false;
        // 默认空发票抬头
        private String invoiceTitle = "";

        // 【核心技巧：链式点单】每个方法填完后都 return this（把草稿纸自己递回来），
        // 这样就能串成一条顺滑的链条：Order.builder().productId(90012).stock(5).quantity(3)...，带名字填绝不传反！
        public Builder productId(int productId) {
            this.productId = productId;
            return this;
        }

        public Builder stock(int stock) {
            this.stock = stock;
            return this;
        }

        public Builder quantity(int quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder buyerName(String buyerName) {
            this.buyerName = buyerName;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder items(List<String> items) {
            this.items = items;
            return this;
        }

        public Builder shipMethod(String shipMethod) {
            this.shipMethod = shipMethod;
            return this;
        }

        public Builder couponId(long couponId) {
            this.couponId = couponId;
            return this;
        }

        public Builder discountAmount(double discountAmount) {
            this.discountAmount = discountAmount;
            return this;
        }

        public Builder shippingFee(double shippingFee) {
            this.shippingFee = shippingFee;
            return this;
        }

        public Builder remark(String remark) {
            this.remark = remark;
            return this;
        }

        public Builder urgent(boolean urgent) {
            this.urgent = urgent;
            return this;
        }

        public Builder needInvoice(boolean needInvoice) {
            this.needInvoice = needInvoice;
            return this;
        }

        public Builder gift(boolean gift) {
            this.gift = gift;
            return this;
        }

        public Builder invoiceTitle(String invoiceTitle) {
            this.invoiceTitle = invoiceTitle;
            return this;
        }

        // ==================== 【拆雷关键 3：build() 统一出厂质检关！】 ====================
        // 草稿纸写完交给 build()，质检员按下面 8 条军规逐条核对；
        // 哪怕只有 1 条不通过就当场报错拒造，绝不放任何“半成品”或“超卖脏订单”流出大门！
        public Order build() {
            // 质检第 1 条：商品编号必须是正整数，不能忘填或填成负数
            if (productId <= 0) {
                throw new IllegalArgumentException("productId 必须大于 0");
            }
            // 质检第 2 条：库存不能是负数
            if (stock < 0) {
                throw new IllegalArgumentException("stock 不能为负数");
            }
            // 质检第 3 条：至少得买 1 件，不能买 0 件或负数件
            if (quantity <= 0) {
                throw new IllegalArgumentException("购买数量 quantity 必须大于 0");
            }
            // 质检第 4 条（防超卖大关！）：买的数量绝不能大于现有库存，直接把“5 件库存卖 100 单”扼杀在摇篮里！
            if (quantity > stock) {
                throw new IllegalArgumentException("购买数量超过库存，禁止超卖: quantity=" + quantity + ", stock=" + stock);
            }
            // 质检第 5 条（必填项大关！）：收货人、电话、地址三样一个都不能空，彻底消灭“半成品订单”
            if (isBlank(buyerName) || isBlank(phone) || isBlank(address)) {
                throw new IllegalArgumentException("收货人、电话、地址不能为空");
            }
            // 质检第 6 条：订单里至少要有一件商品，不能下空车单
            if (items == null || items.isEmpty()) {
                throw new IllegalArgumentException("订单商品列表 items 不能为空");
            }
            // 质检第 7 条：优惠金额和运费不能倒贴成负数
            if (discountAmount < 0 || shippingFee < 0) {
                throw new IllegalArgumentException("优惠金额与运费不能为负数");
            }
            // 质检第 8 条（跨字段联动检查！）：如果勾了“要发票”，就必须把发票抬头写清楚，少填照样拒造！
            if (needInvoice && isBlank(invoiceTitle)) {
                throw new IllegalArgumentException("需要开票时 invoiceTitle 不能为空");
            }
            // 全部 8 条质检绿灯通过！敲开 private 构造方法，把草稿正式盖章封口变成不可变的 Order 成品！
            return new Order(this);
        }

        private static boolean isBlank(String value) {
            return value == null || value.isBlank();
        }
    }
}
