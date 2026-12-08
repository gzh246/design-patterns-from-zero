package com.designpatterns.fromzero.principles.p02_principles;

import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.ApiToMemoryPipeline;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.CouponPricingService;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.CouponStrategy;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.EmailService;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.FixedCoupon;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.InMemoryOrderDao;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.NewUserCoupon;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.OrderDao;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.OrderService;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.PercentCoupon;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.UserAccountService;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after.UserReportService;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before.ApiDataPipeline;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before.CouponCalculator;
import com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before.UserService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【四大设计原则对比实验室】一口气看懂单一职责、开闭、依赖倒置、接口隔离这四个原则。
 * 每一条原则都配了一组“改造前（before）vs 改造后（after）”的现场小剧情，跑一遍就能眼见为实！
 */
class SrpOcpDipIspTest {

    // ==================== 1. 单一职责原则：一个人只专心干一件事 ====================

    @Test
    void before_srpMixesAuthEmailAndExportInSingleClass() {
        // 【改造前】请出那个什么活都一把抓的全能打杂工 UserService
        UserService userService = new UserService();
        // 帮新用户 alice 注册账号，顺手就被迫绑定了发欢迎邮件的动作
        userService.register("alice", "123456", "alice@shop.test");

        // 逐项检查，看看他一个人背了三口锅：
        // 锅 1：管账号登录（确实能用 123456 登录成功）
        assertTrue(userService.login("alice", "123456"));
        // 锅 2：管发邮件（注册顺手发了 1 封欢迎邮件）
        assertEquals(1, userService.getSentEmails().size());
        // 锅 3：管导出报表（连导出用户名单都堆在同一个类里——三部门改谁都会撞车！）
        assertEquals("alice", userService.exportUserData());
    }

    @Test
    void after_srpSeparatesUserAccountEmailAndReportServices() {
        // 【改造后】把活拆给三位专职同事，每人只干自己最擅长的一件事：
        // 专职 1：账号管家（只管注册登录）
        UserAccountService accountService = new UserAccountService();
        // 专职 2：专职邮递员（只管发邮件）
        EmailService emailService = new EmailService();
        // 专职 3：报表小助手（只管导出名单）
        UserReportService reportService = new UserReportService();

        // 账号管家只管把 alice 登记进小本本，干完就收工
        accountService.register("alice", "123456");
        // 邮递员单独发欢迎邮件，以后运营改邮件模板完全碰不到账号管家
        emailService.sendWelcomeEmail("alice@shop.test");

        // 三个人分别验收：
        // 账号管家：alice 登录通过
        assertTrue(accountService.login("alice", "123456"));
        // 邮递员：发信记录里稳稳躺着给 alice 的欢迎邮件
        assertEquals(List.of("alice@shop.test:欢迎加入电商平台"), emailService.getSentEmails());
        // 报表小助手：从账号管家那里拿来用户名清单，清清爽爽导出 CSV
        assertEquals("alice", reportService.exportCsv(accountService.registeredUsernames()));
    }

    // ==================== 2. 开闭原则：加新玩法只需加新类，不用改老代码 ====================

    @Test
    void before_ocpFallsBackWhenUnknownCouponTypeIsAddedWithoutModifyingCalculator() {
        // 【改造前】搬出把券种用 if-else 写死的老算价器
        CouponCalculator calculator = new CouponCalculator();

        // 试试老的 8 折券（"percent"）：100 元变成 80 元（末尾的 0.001 是小数点误差允许范围，防止电脑算小数差一点点）
        assertEquals(80.0, calculator.calculate("percent", 100.0), 0.001);
        // 再试试不改源码直接传新券 "fullReduction"：老代码压根不认识它，悄悄退回原价 200.0 元，顾客白忙一场！
        assertEquals(200.0, calculator.calculate("fullReduction", 200.0), 0.001);
    }

    @Test
    void after_ocpAllowsAddingNewCouponWithoutModifyingExistingCode() {
        // 【改造后】换成只认“优惠券统一合同（CouponStrategy）”的新算价台
        CouponPricingService pricingService = new CouponPricingService();

        // 先验三张老优惠券积木，确认它们全都没受影响：
        // 8 折券：100 元 -> 80 元
        assertEquals(80.0, pricingService.applyCoupon(new PercentCoupon(), 100.0), 0.001);
        // 直减 20 元券：100 元 -> 80 元
        assertEquals(80.0, pricingService.applyCoupon(new FixedCoupon(), 100.0), 0.001);
        // 新人半价券：100 元 -> 50 元
        assertEquals(50.0, pricingService.applyCoupon(new NewUserCoupon(), 100.0), 0.001);

        // 重点来了！临时加一张“满 200 减 50”的新券（这里用箭头语法 Lambda 一行写完规则），
        // 算价台和老优惠券一行源码都没动，直接插上去就稳稳算出 150.0 元——这就是“对扩展开放、对修改关闭”！
        CouponStrategy fullReduction = amount -> amount >= 200.0 ? amount - 50.0 : amount;
        assertEquals(150.0, pricingService.applyCoupon(fullReduction, 200.0), 0.001);
    }

    // ==================== 3. 依赖倒置原则：认“岗位合同”不认死某一个具体工人 ====================

    @Test
    void before_dipHardcodesMySqlDaoInsideOrderService() {
        // 【改造前】老版 OrderService 肚子里直接焊死了 new MySqlOrderDao()
        com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before.OrderService orderService =
                new com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before.OrderService();
        // 下了一笔编号为 ORD-99 的订单
        orderService.createOrder("ORD-99");

        // 果然订单死绑着 "MYSQL:" 前缀落盘，外面根本没法给它塞进内存仓库或测试假替身！
        assertEquals(List.of("MYSQL:ORD-99"), orderService.listSavedOrders());
    }

    @Test
    void after_dipInjectsOrderDaoAbstractionCleanly() {
        // 【改造后】新版 OrderService 只认 OrderDao 合同，我们在外面把“内存仓库”递给它用
        OrderService memoryService = new OrderService(new InMemoryOrderDao());
        // 同样下了一笔 ORD-99 的订单
        memoryService.createOrder("ORD-99");

        // 验货：订单顺利写进了内存仓库（前缀变成 "MEM:"），根本不用装 MySQL 数据库！
        assertEquals(List.of("MEM:ORD-99"), memoryService.listSavedOrders());

        // 再玩个更酷的：现场准备一个偷看小本本，再按 OrderDao 合同捏一个假仓库替身
        List<String> captured = new ArrayList<>();
        OrderDao mockDao = new OrderDao() {
            @Override
            public void save(String orderId) {
                // 假仓库收到订单后，贴上 "MOCK:" 标签记在我们的偷看小本本里
                captured.add("MOCK:" + orderId);
            }

            @Override
            public List<String> findAll() {
                // 发一份偷看小本本的只读复印件
                return List.copyOf(captured);
            }
        };

        // 把假仓库从大门递给 OrderService（源码一行不改），单元测试彻底脱离真实数据库，又快又稳！
        OrderService testService = new OrderService(mockDao);
        testService.createOrder("ORD-100");
        assertEquals(List.of("MOCK:ORD-100"), testService.listSavedOrders());
    }

    // ==================== 4. 接口隔离原则：胖合同撕成小卡片，会啥才签啥 ====================

    @Test
    void before_ispForcesUnusedMethodsToThrowUnsupportedOperation() {
        // 【改造前】ApiDataPipeline 被迫签了有 6 个条款的胖合同 DataProcessor
        ApiDataPipeline pipeline = new ApiDataPipeline();

        // 先试它真正会干的两件事：读 API 再转大写，确实能跑通
        assertEquals("{\"SKU\":\"SKU-100\",\"PRICE\":99.0}", pipeline.process(pipeline.readFromApi()));

        // 再试被迫凑数的另外 4 个方法——每一个都是埋好的地雷，谁调谁爆炸（抛 UnsupportedOperationException）！
        // 地雷 1：强行让它读数据库 -> 炸！
        assertThrows(UnsupportedOperationException.class, pipeline::readFromDb);
        // 地雷 2：强行让它读硬盘文件 -> 炸！
        assertThrows(UnsupportedOperationException.class, pipeline::readFromFile);
        // 地雷 3：强行让它写数据库 -> 炸！
        assertThrows(UnsupportedOperationException.class, () -> pipeline.writeToDb("x"));
        // 地雷 4：强行让它写硬盘文件 -> 炸！
        assertThrows(UnsupportedOperationException.class, () -> pipeline.writeToFile("x"));
    }

    @Test
    void after_ispImplementsOnlyNeededInterfaces() {
        // 【改造后】胖合同拆成小卡片后，ApiToMemoryPipeline 只签了“读 API”和“转格式”两张小合同
        ApiToMemoryPipeline pipeline = new ApiToMemoryPipeline();

        // 干干净净一键跑完一次全流程，既算出正确的大写结果，身上也没有任何一碰就炸的多余地雷！
        assertEquals("{\"SKU\":\"SKU-100\",\"PRICE\":99.0}", pipeline.runOnce());
    }
}
