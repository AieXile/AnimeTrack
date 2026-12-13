package com.aiexile.animetrack.baselineprofile

import android.os.SystemClock
import androidx.benchmark.macro.ArtMetric
import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.ExperimentalMacrobenchmarkApi
import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MemoryUsageMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.Rule
import org.junit.Test

/** 参数 benchmarkCount 取 100/1000/5000/10000，benchmarkIterations 控制重复次数。 */
@OptIn(ExperimentalMetricApi::class, ExperimentalMacrobenchmarkApi::class)
class HomePerformanceBenchmark {
    @get:Rule val rule = MacrobenchmarkRule()
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val journey = BaselineUiJourney(device)
    private val args = InstrumentationRegistry.getArguments()
    private val count = args.getString("benchmarkCount")?.toInt() ?: 1_000
    private val iterations = args.getString("benchmarkIterations")?.toInt() ?: 5
    private val style = args.getString("benchmarkStyle") ?: "STANDARD"
    // 部分 ROM 不响应 INSTALL_PROFILE 广播，可配合 adb install-multiple 安装同构建的 .dm。
    private val compilation = when (args.getString("benchmarkCompilation")) {
        null, "none" -> CompilationMode.None()
        "baseline" -> CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require, warmupIterations = 0)
        "install-dm" -> CompilationMode.Ignore()
        else -> error("未知的 benchmarkCompilation")
    }

    private fun verifyInstalledProfile() {
        if (compilation !is CompilationMode.Ignore) return
        val dump = device.executeShellCommand("pm art dump ${BaselineUiJourney.PACKAGE_NAME}")
        check(dump.lineSequence().any {
            "[status=speed-profile]" in it && "[reason=install-dm]" in it && "[primary-abi]" in it
        }) { "未检测到安装时编译的 Profile，请核对 APK 和 .dm 文件及设备的 pm art 支持" }
    }

    // 部分 ROM 不分发 DROP_SHADER_CACHE，默认只杀进程；benchmarkDropCaches=true 走完整 COLD。
    @Test fun coldStartup() {
        val dropCaches = args.getString("benchmarkDropCaches").toBoolean()
        journey.prepare(style, count)
        verifyInstalledProfile()
        rule.measureRepeated(
            packageName = BaselineUiJourney.PACKAGE_NAME,
            metrics = listOf(StartupTimingMetric()),
            compilationMode = compilation,
            iterations = iterations, startupMode = if (dropCaches) StartupMode.COLD else null,
            setupBlock = {
                pressHome()
                if (!dropCaches) killProcess()
            }
        ) {
            startActivityAndWait()
            SystemClock.sleep(1_500) // 让包含 Splash 退出和网格布局的 reportFullyDrawn 进入 trace
        }
        verifyInstalledProfile()
    }

    @Test fun standardScroll() = frames("STANDARD") { scrollGrid() }
    @Test fun hazeScroll() = frames("HAZE") { scrollGrid() }
    @Test fun liquidGlassScroll() = frames("LIQUID_GLASS") { scrollGrid() }
    @Test fun detailRoundTrip() = frames(style) { openDetailAndBack() }

    private fun frames(material: String, action: BaselineUiJourney.() -> Unit) {
        journey.prepare(material, count)
        verifyInstalledProfile()
        rule.measureRepeated(
            packageName = BaselineUiJourney.PACKAGE_NAME,
            metrics = listOf(
                FrameTimingMetric(), MemoryUsageMetric(MemoryUsageMetric.Mode.Max), ArtMetric(), HomeTraceMetric()
            ),
            compilationMode = compilation,
            iterations = iterations,
            setupBlock = {
                startActivityAndWait()
                SystemClock.sleep(1_000)
                check(device.currentPackageName == BaselineUiJourney.PACKAGE_NAME)
            }
        ) { journey.action() }
        verifyInstalledProfile()
    }
}
