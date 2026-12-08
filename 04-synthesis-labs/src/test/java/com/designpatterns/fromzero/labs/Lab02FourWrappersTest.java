package com.designpatterns.fromzero.labs;

import com.designpatterns.fromzero.labs.lab02_four_wrappers.Shipping;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.adapter.ShippingAdapter;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.adapter.ThirdPartyLogisticsSdk;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.decorator.InsuranceShippingDecorator;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.decorator.SmsShippingDecorator;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.decorator.StandardShipping;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.facade.FulfillmentFacade;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.facade.InventorySubsystem;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.facade.WarehouseSubsystem;
import com.designpatterns.fromzero.labs.lab02_four_wrappers.proxy.ShippingProxy;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【Lab 02 手把手对照实验】四个“穿外套（包一层）”模式大比拼 + 真实项目的叠罗汉合体！
 *
 * 它们代码看着都是“一个对象包着另一个对象”，但穿外套的理由完全不一样：
 * - 适配器（Adapter）：转接头翻译——插头对不上，翻成我们能认的插座；
 * - 装饰器（Decorator）：一层层穿外套加功能——想加短信加短信，想加保价加保价，还能随便换穿衣顺序；
 * - 代理（Proxy）：门卫拦在门口查证件——没通行证直接挡回去，放行了也记门卫小本本；
 * - 门面（Facade）：把一堆杂活收成一个大按钮——按一下自动跑完库存、仓库、发货三件事！
 */
class Lab02FourWrappersTest {

    @Test
    void adapter_translatesThirdPartySignatureToUnifiedShipping() {
        // 实验 1（转接头翻译）：第三方快递工具只认“地址、整数克、订单号”，
        // 套上 ShippingAdapter 转接头后，我们照常按“订单号、地址、2.5 公斤”调用，它自动翻译成 2500g！
        Shipping adapted = new ShippingAdapter(new ThirdPartyLogisticsSdk());
        String result = adapted.ship("ORD-100", "Shanghai", 2.5);
        assertEquals("3P[ORD-100->Shanghai,2500g]", result);
    }

    @Test
    void decorator_stacksEnhancementsInArbitraryOrder() {
        // 实验 2（一层层加厚加功能）：先准备穿在最里面的打底秋衣（StandardShipping），
        // 再用两种不同的顺序往上叠穿“短信外套”和“保价外套”
        Shipping base = new StandardShipping();
        Shipping smsThenInsured = new InsuranceShippingDecorator(new SmsShippingDecorator(base));
        Shipping insuredThenSms = new SmsShippingDecorator(new InsuranceShippingDecorator(base));

        // 看看回执单末尾的标签顺序：穿在最里层的外套先盖章，外层外套紧跟着往后贴
        assertEquals("SHIP[ORD-1->BJ,1.5kg]+SMS_NOTIFY+INSURED", smsThenInsured.ship("ORD-1", "BJ", 1.5));
        assertEquals("SHIP[ORD-1->BJ,1.5kg]+INSURED+SMS_NOTIFY", insuredThenSms.ship("ORD-1", "BJ", 1.5));
    }

    @Test
    void proxy_enforcesAccessControlAndAuditWithoutChangingBusinessResult() {
        // 实验 3（门卫查证件）：门卫室墙上只写了 ops-alice 的名字，现在站在门口的是游客 guest-bob
        ShippingProxy proxy = new ShippingProxy(new StandardShipping(), Set.of("ops-alice"), "guest-bob");
        // 游客没有通行证，门卫大叔当场吹哨报错，根本进不了发货室
        assertThrows(SecurityException.class, () -> proxy.ship("ORD-2", "GZ", 1.0));

        // 换成白名单里的 ops-alice 来刷卡，门卫放行！注意回执单一个字都没被改动，只是门卫小本本多了两条记录
        proxy.setCurrentOperator("ops-alice");
        String result = proxy.ship("ORD-2", "GZ", 1.0);
        assertEquals("SHIP[ORD-2->GZ,1.0kg]", result);
        assertEquals(List.of("DENY operator=guest-bob orderId=ORD-2", "ALLOW operator=ops-alice orderId=ORD-2"),
                proxy.getAuditLogs());
    }

    @Test
    void composition_facadeWrapsProxyDecoratorAdapterStackCleanly() {
        // 实验 4（四个好兄弟合体叠罗汉）：真实工程里它们不是冤家，而是完美搭档！
        // 从里往外一层一层穿起来：
        // 第 1 层：转接头把第三方快递翻译成标准接口
        Shipping adapted = new ShippingAdapter(new ThirdPartyLogisticsSdk());
        // 第 2 层：往外面依次套上“短信外套”和“保价外套”
        Shipping decorated = new InsuranceShippingDecorator(new SmsShippingDecorator(adapted));
        // 第 3 层：最外面派门卫大叔把门，只放行 system-fulfill
        ShippingProxy proxied = new ShippingProxy(decorated, Set.of("system-fulfill"), "system-fulfill");

        // 第 4 层：把库存、仓库和上面整套发货链路全收进一个“一键发货大按钮”门面里
        InventorySubsystem inventory = new InventorySubsystem();
        WarehouseSubsystem warehouse = new WarehouseSubsystem();
        FulfillmentFacade facade = new FulfillmentFacade(inventory, warehouse, proxied);

        // 调用方轻松到只要按一下大按钮！背后悄悄串完：扣库存 -> 通知仓库 -> 门卫放行 -> 翻译发货 -> 短信 -> 保价
        String receipt = facade.shipOrder("ORD-999", "SKU-COFFEE", 2, "Hangzhou", 1.2);
        assertEquals("3P[ORD-999->Hangzhou,1200g]+SMS_NOTIFY+INSURED", receipt);
        assertEquals(List.of("ORD-999:SKU-COFFEEx2"), warehouse.getDispatches());
        assertTrue(proxied.getAuditLogs().get(0).startsWith("ALLOW"));
    }
}
