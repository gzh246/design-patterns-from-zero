package com.designpatterns.fromzero.creational.p06_builder.before;

import java.util.List;

/**
 * 【反面教材·一 #06】16 个参数排成超长一队的“望远镜构造方法”订单（TelescopicOrder）。
 *
 * 用生活来打比方：
 * 去奶茶店点单，店员不给你点单小纸条，而是要求你一口气背出 16 个选项的顺序，中间连名字都不许念！
 * 结果相邻的两个整数（商品编号 productId 和库存 stock）一不小心说反了：
 * Java 编译器一看“反正都是整数，语法没错！”根本不拦你，直接把商品编号 90012 当成库存！
 * 仓库里明明只有 5 件货，系统却以为有 90012 件，瞬间让人买走 100 单造成严重超卖；
 * 相邻的两个文字（手机号和地址）说反了，快递小哥对着“13800138000”这串电话号码怎么发货呀！
 */
public class TelescopicOrder {

    // 下面 16 个字段虽然加了 final（写好后不能改），但全都塞在同一个超长构造方法里按顺序硬填，极易填串位！
    // 商品编号（整数）——和下面库存紧挨着，都是 int，超容易传反！
    private final int productId;
    // 仓库现有库存（整数）
    private final int stock;
    // 客人想买几件（整数）
    private final int quantity;
    // 买家的名字（文字）
    private final String buyerName;
    // 买家的手机号（文字）——和下面收货地址紧挨着，都是 String，也超容易传反！
    private final String phone;
    // 收货地址（文字）
    private final String address;
    // 购物车里的商品编码列表
    private final List<String> items;
    // 快递配送方式（如顺丰 SF、普通 STANDARD）
    private final String shipMethod;
    // 使用的优惠券编号
    private final long couponId;
    // 优惠券减免了多少钱
    private final double discountAmount;
    // 运费多少钱
    private final double shippingFee;
    // 买家留言备注
    private final String remark;
    // 是否加急发货（开关：true/false）——下面三个 boolean 排排坐，调用时只看 true, false, true 根本蒙圈！
    private final boolean urgent;
    // 是否需要开发票（开关：true/false）
    private final boolean needInvoice;
    // 是否作为礼物包装（开关：true/false）
    private final boolean gift;
    // 发票抬头名称
    private final String invoiceTitle;

    // 【事故爆雷口】16 个参数排成一长队，而且连续出现 3 个 int、3 个 String、3 个 boolean！
    // 只要手滑把相邻两个同类型参数写颠倒，编译器不仅不提醒，还会把错误订单直接放上生产线！
    public TelescopicOrder(
            // 【地雷 1】商品编号和库存都是 int 且紧挨着：传反后 90012 号商品会被当成 90012 件库存！
            int productId,
            int stock,
            int quantity,
            String buyerName,
            // 【地雷 2】手机号和地址都是 String 且紧挨着：传反后仓库对着手机号发货，彻底抓瞎！
            String phone,
            String address,
            List<String> items,
            String shipMethod,
            long couponId,
            double discountAmount,
            double shippingFee,
            String remark,
            // 【地雷 3】连续三个 boolean，看调用处的 true, false, true 就像猜灯谜，谁记得哪个是加急、哪个要发票？
            boolean urgent,
            boolean needInvoice,
            boolean gift,
            String invoiceTitle
    ) {
        // 构造方法里也没有任何质检关卡，传进什么脏数据就原封不动照单全收
        this.productId = productId;
        this.stock = stock;
        this.quantity = quantity;
        this.buyerName = buyerName;
        this.phone = phone;
        this.address = address;
        this.items = items;
        this.shipMethod = shipMethod;
        this.couponId = couponId;
        this.discountAmount = discountAmount;
        this.shippingFee = shippingFee;
        this.remark = remark;
        this.urgent = urgent;
        this.needInvoice = needInvoice;
        this.gift = gift;
        this.invoiceTitle = invoiceTitle;
    }

    // 模拟下游结账检查：“购买数量 <= 库存”就放行！
    // 一旦把商品编号 90012 错当成了库存，买 100 件也能轻松通过检查，当场超卖！
    public boolean allowsCheckoutByMistakenStock() {
        return quantity <= stock;
    }

    // 下面是 16 个字段的只读查询方法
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
}
