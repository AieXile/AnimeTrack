package com.aiexile.animetrack.baselineprofile

import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.File

/**
 * 采集专用 UI 驱动。
 *
 * 使用简体中文采集包的语义节点确认页面，避免布局变化后误点或退出应用。
 */
internal class BaselineUiJourney(private val device: UiDevice) {
    private val testContext = InstrumentationRegistry.getInstrumentation().context
    private val appContext: Context by lazy { testContext.createPackageContext(PACKAGE_NAME, 0) }
    private var phase = "prepare"

    private val width = device.displayWidth
    private val height = device.displayHeight

    fun prepare(style: String, count: Int = 1_000) {
        check(android.os.Build.VERSION.SDK_INT >= 33) {
            "三档材质自动采集要求 Android 13+，不使用需要 root 的回退路径"
        }
        check(PACKAGE_NAME.endsWith(".benchmark"))
        phase = "$style/setup"
        device.wakeUp()
        // 启动前先核对安装包；绝不对正式包执行 force-stop / clear / uninstall。
        appContext.packageManager.getApplicationInfo(PACKAGE_NAME, 0)
        mark("launching benchmark app with $style")
        require(style in setOf("STANDARD", "HAZE", "LIQUID_GLASS"))
        require(count in setOf(100, 1_000, 5_000, 10_000))
        launchFresh(style, count)
        val deadline = SystemClock.elapsedRealtime() + 30_000
        while (true) {
            val pid = device.executeShellCommand("pidof -s $PACKAGE_NAME").trim()
            if (pid.toIntOrNull() != null && device.executeShellCommand(
                    "logcat -d --pid=$pid -s BenchmarkFixture:I"
                ).contains("ready $style $count")) break
            check(SystemClock.elapsedRealtime() < deadline) { failMessage("fixture timeout") }
            SystemClock.sleep(250)
        }
        mark("$style prepared")
    }

    fun runtimeMark(message: String) = mark(message)

    fun runHotPaths(style: String) {
        phase = "$style/hotpaths"
        openDetailAndBack()
        navigateTabs()
        scrollGrid()
        mark("hot paths complete")
    }

    fun scrollGrid() {
        mark("grid fling down/up")
        swipe(0.5f, 0.72f, 0.5f, 0.30f, 120)
        SystemClock.sleep(600)
        swipe(0.5f, 0.30f, 0.5f, 0.72f, 120)
        SystemClock.sleep(600)
        swipe(0.5f, 0.80f, 0.5f, 0.20f, 90)
        SystemClock.sleep(600)
        swipe(0.5f, 0.20f, 0.5f, 0.80f, 90)
        SystemClock.sleep(600)
    }

    fun openDetailAndBack() {
        mark("open detail and back")
        tap(By.descStartsWith("Profile Sample "))
        node(By.text("观看进度"))
        SystemClock.sleep(1_200)
        val hint = By.text("未关联 Bangumi").pkg(PACKAGE_NAME)
        if (device.hasObject(hint)) {
            checkForeground()
            device.pressBack()
            check(device.wait(Until.gone(hint), 3_000))
            SystemClock.sleep(400)
        }
        scrollPage()
        checkForeground()
        device.pressBack()
        node(By.desc("首页"))
        SystemClock.sleep(900)
    }

    private fun navigateTabs() {
        for ((tab, marker) in listOf("设置" to "同步你的追番数据", "看板" to "追番看板", "时间线" to "正在观看")) {
            tap(By.desc(tab))
            node(By.text(marker))
            mark("$tab ready")
            SystemClock.sleep(900)
            scrollPage()
        }
        tap(By.desc("首页"))
        node(By.descStartsWith("Profile Sample "))
        SystemClock.sleep(700)
    }

    private fun scrollPage() {
        swipe(0.5f, 0.75f, 0.5f, 0.35f, 300)
        SystemClock.sleep(500)
        swipe(0.5f, 0.35f, 0.5f, 0.75f, 300)
        SystemClock.sleep(500)
    }

    private fun swipe(fromX: Float, fromY: Float, toX: Float, toY: Float, durationMs: Int) {
        checkForeground()
        device.executeShellCommand(
            "input swipe ${px(fromX)} ${py(fromY)} ${px(toX)} ${py(toY)} $durationMs"
        )
    }

    private fun checkForeground() {
        check(device.currentPackageName == PACKAGE_NAME) { "[$phase] 采集包已离开前台" }
    }

    private fun node(selector: BySelector) = checkNotNull(
        device.wait(Until.findObject(selector.pkg(PACKAGE_NAME)), 5_000)
    ) { "[$phase] 采集包未找到 $selector" }

    private fun tap(selector: BySelector) {
        val target = node(selector)
        checkForeground()
        target.click()
    }

    private fun px(fraction: Float) = (width * fraction).toInt()
    private fun py(fraction: Float) = (height * fraction).toInt()

    private fun launchFresh(style: String, count: Int) {
        device.executeShellCommand("am force-stop $PACKAGE_NAME")
        // 部分 ROM 的 -W 会卡住，由 prepare 轮询该进程的样本就绪日志。
        device.executeShellCommand(
            "am start -n $PACKAGE_NAME/com.aiexile.animetrack.MainActivity " +
                "--es benchmark_style $style --ei benchmark_count $count"
        )
        SystemClock.sleep(500)
    }

    private fun mark(message: String) = Log.i("BaselineJourney", "$phase: $message")

    private fun failMessage(reason: String): String {
        val directory = File(testContext.getExternalFilesDir(null), "baseline-failures").apply { mkdirs() }
        val filename = phase.replace('/', '_')
        runCatching { device.takeScreenshot(File(directory, "$filename.png")) }
        return "[$PACKAGE_NAME][$phase] $reason; diagnostics=$directory"
    }

    companion object {
        const val PACKAGE_NAME = "com.aiexile.animetrack.benchmark"
    }
}
