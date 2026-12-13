package com.aiexile.animetrack.baselineprofile

import android.os.SystemClock
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MemoryUsageMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test

/** 需要可查询无障碍节点的设备和简体中文采集包。独立运行，不参与 Profile 录制。 */
class HomeInteractionBenchmark {
    @get:Rule val rule = MacrobenchmarkRule()
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val args = InstrumentationRegistry.getArguments()
    private val count = args.getString("benchmarkCount")?.toInt() ?: 1_000
    private val material = args.getString("benchmarkStyle") ?: "STANDARD"
    private val firstTitle = "Profile Sample ${count.toString().padStart(5, '0')}"
    private val stack = "sample-${count / 10 - 1}"

    private fun node(selector: BySelector): UiObject2 = checkNotNull(
        device.wait(Until.findObject(selector.pkg(BaselineUiJourney.PACKAGE_NAME)), 5_000)
    ) { "采集包未找到 $selector" }

    private fun tap(selector: BySelector) {
        val point = node(selector).visibleCenter
        device.click(point.x, point.y)
    }

    private fun longPress(selector: BySelector) {
        val point = node(selector).visibleCenter
        device.swipe(point.x, point.y, point.x, point.y, 140)
    }

    @Test fun search() = measure {
        tap(By.desc("搜索"))
        node(By.clazz("android.widget.EditText"))
        device.executeShellCommand("input text 00008")
        node(By.text("Profile Sample 00008"))
        tap(By.desc("清除"))
        tap(By.desc("关闭搜索"))
        node(By.text(firstTitle))
    }

    @Test fun sort() = measure {
        tap(By.desc("筛选"))
        tap(By.text("首字母排序"))
        node(By.text("sample-0"))
        tap(By.desc("筛选"))
        tap(By.text("自动排序"))
        node(By.text(firstTitle))
    }

    @Test fun series() = measure {
        longPress(By.text(stack))
        // 堆叠时也可能暴露季标题，必须确认系列标题已消失再检查展开内容。
        check(device.wait(Until.gone(By.text(stack).pkg(BaselineUiJourney.PACKAGE_NAME)), 5_000)) {
            "系列未展开: $stack"
        }
        val season = "Profile Sample ${(count - 9).toString().padStart(5, '0')}"
        node(By.text(season))
        SystemClock.sleep(500)
        longPress(By.text(season))
        node(By.text(stack))
    }

    // 重新造数后首次进详情可能出现匹配引导，先在计时区间外处理并验证正常返回。
    @Test fun verifiedDetailRoundTrip() = measure(preparePage = {
        tap(By.desc(firstTitle))
        node(By.text("观看进度"))
        SystemClock.sleep(1_200)
        val hint = By.text("未关联 Bangumi").pkg(BaselineUiJourney.PACKAGE_NAME)
        if (device.hasObject(hint)) {
            device.pressBack()
            check(device.wait(Until.gone(hint), 3_000)) { "匹配引导未关闭" }
            SystemClock.sleep(400)
        }
        device.pressBack()
        node(By.desc(firstTitle))
        SystemClock.sleep(900)
    }) {
        tap(By.desc(firstTitle))
        node(By.text("观看进度"))
        SystemClock.sleep(1_200)
        check(!device.hasObject(By.text("未关联 Bangumi").pkg(BaselineUiJourney.PACKAGE_NAME)))
        device.pressBack()
        node(By.desc(firstTitle))
        SystemClock.sleep(900)
        check(!device.hasObject(By.text("观看进度").pkg(BaselineUiJourney.PACKAGE_NAME)))
    }

    @Test fun progress() = measure {
        tap(By.desc(firstTitle))
        node(By.text("观看进度"))
        val initial = count % 12
        tap(By.text("+"))
        node(By.text("第 ${initial + 1} / 12 集"))
        tap(By.text("-"))
        node(By.text("第 $initial / 12 集"))
        device.pressBack()
        node(By.desc(firstTitle))
    }

    @Test fun timeline() = measure {
        tap(By.desc("时间线"))
        node(By.text("正在观看"))
        device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4,
            device.displayWidth / 2, device.displayHeight / 4, 35)
        SystemClock.sleep(600)
        tap(By.desc("首页"))
        node(By.text(firstTitle))
    }

    @Test fun liquidNavigationStaysAtBottom() = measure("LIQUID_GLASS") {
        val home = node(By.desc("首页")).visibleBounds
        val add = node(By.desc("添加番剧")).visibleBounds
        device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4,
            device.displayWidth / 2, device.displayHeight / 4, 40)
        node(By.desc("返回顶部"))
        SystemClock.sleep(800)
        fun checkPosition() {
            val actualHome = node(By.desc("首页")).visibleBounds
            check(home == actualHome) { "导航栏偏移：首页 $home → $actualHome" }
            val actualAdd = node(By.desc("添加番剧")).visibleBounds
            check(add == actualAdd) { "添加按钮偏移：$add → $actualAdd" }
        }
        checkPosition()
        check(node(By.desc("返回顶部")).visibleBounds.bottom < add.top)
        // 短样本能在有界次数内滚到底。最后一个独立的已弃番条目是 7（3 属于系列）。
        if (count == 100) {
            val last = By.text("Profile Sample 00007").pkg(BaselineUiJourney.PACKAGE_NAME)
            fun dragUp(steps: Int) {
                device.swipe(device.displayWidth / 2, device.displayHeight * 4 / 5,
                    device.displayWidth / 2, device.displayHeight / 6, steps)
                SystemClock.sleep(900)
            }
            var attempts = 0
            while (!device.hasObject(last) && attempts++ < 10) dragUp(18)
            check(device.hasObject(last)) { "未到达末行" }
            dragUp(30)
            val end = checkNotNull(device.findObject(last)).visibleBounds
            checkPosition()
            dragUp(100)
            check(checkNotNull(device.findObject(last)).visibleBounds == end) { "末行仍在移动" }
            checkPosition()
            check(node(By.desc("返回顶部")).visibleBounds.bottom < add.top)
        }
        tap(By.desc("返回顶部"))
        check(device.wait(Until.gone(By.desc("返回顶部").pkg(BaselineUiJourney.PACKAGE_NAME)), 5_000))
        node(By.text(firstTitle))
        checkPosition()
    }

    private fun settingsMarker(layout: String): BySelector = when (layout) {
        "bento" -> By.desc("编辑布局")
        "list" -> By.desc("搜索")
        else -> error("未知设置布局 $layout")
    }

    // 只对隔离包操作。通过标题连点切换持久化偏好，避免在计时区间内切换布局。
    private fun prepareSettingsLayout(layout: String) {
        node(By.text(firstTitle))
        SystemClock.sleep(800)
        tap(By.desc("设置"))
        node(By.text("同步你的追番数据"))
        SystemClock.sleep(850)
        if (!device.hasObject(settingsMarker(layout).pkg(BaselineUiJourney.PACKAGE_NAME))) {
            val title = node(By.text("设置")).visibleCenter
            check(title.y < device.displayHeight / 3)
            repeat(5) { device.click(title.x, title.y) }
            node(settingsMarker(layout))
            SystemClock.sleep(900)
        }
        tap(By.desc("首页"))
        node(By.text(firstTitle))
    }

    private fun openSettings() {
        tap(By.desc("设置"))
        node(By.text("同步你的追番数据"))
        SystemClock.sleep(850)
        args.getString("settingsLayout")?.let { node(settingsMarker(it)) }
    }

    // 进入页面和初次加载留在计时区间外，验证上下滑动确实改变了可见内容。
    @Test fun settingsScroll() = measure(settings = true, preparePage = ::openSettings) {
        val login = By.text("同步你的追番数据").pkg(BaselineUiJourney.PACKAGE_NAME)
        val bento = device.hasObject(settingsMarker("bento").pkg(BaselineUiJourney.PACKAGE_NAME))
        val marker = if (bento) By.text("搜索设置…").pkg(BaselineUiJourney.PACKAGE_NAME) else login
        check(device.hasObject(marker))
        repeat(2) {
            val x = device.displayWidth / 2
            val top = device.displayHeight / 4
            val bottom = device.displayHeight * 3 / 4
            device.swipe(x, bottom, x, top, 55)
            SystemClock.sleep(750)
            check(device.wait(Until.gone(marker), 3_000)) { "设置内容没有滚动" }
            device.swipe(x, top, x, bottom, 55)
            SystemClock.sleep(750)
            check(device.wait(Until.hasObject(marker), 3_000)) { "设置内容没有回到顶部" }
        }
    }

    @Test fun settingsRoundTrip() = measure(settings = true) {
        openSettings()
        tap(By.desc("首页"))
        node(By.text(firstTitle))
        SystemClock.sleep(850)
    }

    // 只测真实卡片展开。避开「最近使用」中同名的快捷入口，不把首页切页或返回计入。
    @Test fun openSettingsCard() {
        var point = android.graphics.Point()
        measure(settings = true, layout = "bento", preparePage = {
            openSettings()
            node(settingsMarker("bento"))
            val account = node(By.text("同步你的追番数据")).visibleBounds
            point = device.findObjects(By.text("外观与界面").pkg(BaselineUiJourney.PACKAGE_NAME))
                .single { it.visibleCenter.y > account.bottom }.visibleCenter
        }) {
            check(device.currentPackageName == BaselineUiJourney.PACKAGE_NAME)
            device.click(point.x, point.y)
            node(By.text("外观模式"))
            SystemClock.sleep(600)
        }
    }

    @OptIn(ExperimentalMetricApi::class)
    private fun measure(
        style: String = material,
        settings: Boolean = false,
        layout: String? = args.getString("settingsLayout"),
        preparePage: () -> Unit = {},
        action: () -> Unit
    ) {
        BaselineUiJourney(device).prepare(style, count)
        if (settings && layout != null) prepareSettingsLayout(layout)
        rule.measureRepeated(
            packageName = BaselineUiJourney.PACKAGE_NAME,
            metrics = listOf(FrameTimingMetric(), HomeTraceMetric(), MemoryUsageMetric(MemoryUsageMetric.Mode.Max)),
            compilationMode = if (args.getString("benchmarkFullCompilation").toBoolean()) {
                CompilationMode.Full()
            } else CompilationMode.None(),
            iterations = args.getString("benchmarkIterations")?.toInt() ?: 3,
            setupBlock = {
                killProcess()
                startActivityAndWait()
                node(By.text(firstTitle))
                SystemClock.sleep(800)
                preparePage()
            }
        ) { action() }
    }
}
