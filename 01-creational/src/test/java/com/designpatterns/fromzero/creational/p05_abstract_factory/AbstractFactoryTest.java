package com.designpatterns.fromzero.creational.p05_abstract_factory;

import com.designpatterns.fromzero.creational.p05_abstract_factory.after.Button;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.DarkButton;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.DarkDialog;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.DarkInput;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.DarkThemeFactory;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.Dialog;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.Input;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.LightButton;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.LightDialog;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.LightInput;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.LightThemeFactory;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.ThemeFactory;
import com.designpatterns.fromzero.creational.p05_abstract_factory.after.ThemePageRenderer;
import com.designpatterns.fromzero.creational.p05_abstract_factory.before.IndependentFactoryPage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 【教学演习场 #05】抽象工厂模式的 3 场对照实验。
 *
 * 第 1 场抓“跑 3 个零散小摊买家具”的现行：手滑传错颜色，混搭出暗黑按钮 + 刺眼亮白弹窗；
 * 第 2 场检验“整套同色系专卖店”：递进深色或亮色专卖店，三件套清一色绝不串味；
 * 第 3 场演示“新增一整套护眼绿专卖店”有多轻松：老代码一行不改，直接成套上新！
 */
class AbstractFactoryTest {

    // ==================== 第 1 场戏：抓零散摊位现行（手滑混搭出深色按钮 + 亮色弹窗） ====================
    @Test
    void before_independentFactoriesAllowDarkButtonWithLightDialogMismatch() {
        // ① 准备 + ② 触发：向三个互不认识的小摊分别报颜色，不小心手滑报成了 ("dark", "light", "light")
        IndependentFactoryPage mismatchedPage = new IndependentFactoryPage("dark", "light", "light");

        // ③ 抓现行验货：程序不报任何错，居然真的造出了“深色按钮 + 亮色弹窗”的违和混搭！
        // assertInstanceOf = 检查拿回来的对象是不是我们猜测的那个具体类
        // 核验 1：按钮确实是深色系的 DarkButton
        assertInstanceOf(
                com.designpatterns.fromzero.creational.p05_abstract_factory.before.DarkButton.class,
                mismatchedPage.getButton()
        );
        // 核验 2：弹窗却错拿成了亮色系的 LightDialog！
        assertInstanceOf(
                com.designpatterns.fromzero.creational.p05_abstract_factory.before.LightDialog.class,
                mismatchedPage.getDialog()
        );
        // 核验 3：颜值质检员亮红灯（false）：三件套配色不统一，混搭事故实锤！
        assertFalse(mismatchedPage.isCohesiveTheme(), "独立工厂无法阻止深色按钮与亮色弹窗混搭");
    }

    // ==================== 第 2 场戏：好代码大体检（整套同色系专卖店，绝不混搭串色！） ====================
    @Test
    void after_themeFactoryGuaranteesCohesiveDarkAndLightComponentFamilies() {
        // ① 布置舞台：请出只认整套专卖店门票的装修师（ThemePageRenderer）
        ThemePageRenderer renderer = new ThemePageRenderer();

        // ② 触发 + ③ 验货（深色专卖店）：把 DarkThemeFactory 交给装修师，三件套自动清一色全是深色！
        ThemePageRenderer.RenderedPage darkPage = renderer.renderPage(new DarkThemeFactory());
        // 核验 1：颜值质检员亮绿灯，整页配色完全统一
        assertTrue(darkPage.isCohesiveTheme());
        assertEquals("dark", darkPage.button().theme());
        // 核验 2：拆开礼盒逐一检查，按钮、输入框、弹窗全都是 Dark 家族成员
        assertInstanceOf(DarkButton.class, darkPage.button());
        assertInstanceOf(DarkInput.class, darkPage.input());
        assertInstanceOf(DarkDialog.class, darkPage.dialog());

        // ② 触发 + ③ 验货（亮色专卖店）：只需换一张 LightThemeFactory 门票，整页三件套瞬间一起切成亮色！
        ThemePageRenderer.RenderedPage lightPage = renderer.renderPage(new LightThemeFactory());
        // 核验 1：颜值质检员再次亮绿灯
        assertTrue(lightPage.isCohesiveTheme());
        assertEquals("light", lightPage.button().theme());
        // 核验 2：拆开礼盒逐一检查，三件套全都是 Light 家族成员
        assertInstanceOf(LightButton.class, lightPage.button());
        assertInstanceOf(LightInput.class, lightPage.input());
        assertInstanceOf(LightDialog.class, lightPage.dialog());
    }

    // ==================== 第 3 场戏：体验“加一整套新主题”有多丝滑（零改动老代码！） ====================
    @Test
    void after_addingNewThemeFamilyRequiresZeroChangesToExistingFactories() {
        // ① 准备场景：产品经理说“晚上看屏幕累，加一套护眼绿主题吧！”
        // 用匿名内部类现场新开一家“护眼绿专卖店”，老的深色/亮色专卖店和装修师一行代码都不用动！
        ThemeFactory greenThemeFactory = new ThemeFactory() {
            // 护眼绿专卖店出品 1：护眼绿按钮
            @Override
            public Button createButton() {
                return new Button() {
                    // 报上自己属于护眼绿家族
                    @Override
                    public String theme() {
                        return "green";
                    }

                    // 画出护眼绿按钮
                    @Override
                    public String render() {
                        return "[GreenButton]";
                    }
                };
            }

            // 护眼绿专卖店出品 2：护眼绿输入框
            @Override
            public Input createInput() {
                return new Input() {
                    // 报上自己属于护眼绿家族
                    @Override
                    public String theme() {
                        return "green";
                    }

                    // 画出护眼绿输入框
                    @Override
                    public String render() {
                        return "[GreenInput]";
                    }
                };
            }

            // 护眼绿专卖店出品 3：护眼绿弹窗
            @Override
            public Dialog createDialog() {
                return new Dialog() {
                    // 报上自己属于护眼绿家族
                    @Override
                    public String theme() {
                        return "green";
                    }

                    // 画出护眼绿弹窗
                    @Override
                    public String render() {
                        return "[GreenDialog]";
                    }
                };
            }
        };

        // ② 触发：把新开张的护眼绿专卖店交给老装修师渲染一整页
        ThemePageRenderer.RenderedPage greenPage = new ThemePageRenderer().renderPage(greenThemeFactory);
        // ③ 验货：三件套全自动对齐成护眼绿，颜值质检通过！完美印证口诀“加一行（新主题家族）超轻松”！
        assertTrue(greenPage.isCohesiveTheme());
        assertEquals("green", greenPage.dialog().theme());
    }
}
