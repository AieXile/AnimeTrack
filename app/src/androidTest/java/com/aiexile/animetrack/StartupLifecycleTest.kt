package com.aiexile.animetrack

import android.app.ActivityManager
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.inspector.WindowInspector
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.MediaItem
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.aiexile.animetrack.data.player.service.PlaybackService
import com.aiexile.animetrack.di.AppContainer
import com.aiexile.animetrack.ui.player.PlayerViewModel
import java.io.File
import java.lang.ref.WeakReference
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** 只在 -Panimetrack.startupCheck=true 的空白调试包运行，不接受隐私政策或清除数据。 */
@RunWith(AndroidJUnit4::class)
class StartupLifecycleTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    @androidx.test.filters.SdkSuppress(minSdkVersion = 29)
    @Test fun firstLaunchAndRecreation() {
        assumeTrue(context.packageName.endsWith(".startupcheck"))
        val old = mutableListOf<WeakReference<MainActivity>>()
        val start = SystemClock.uptimeMillis()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            awaitConsentButton()
            Log.i("StartupCheck", "launchToConsentMs=${SystemClock.uptimeMillis() - start}")
            repeat(3) {
                scenario.onActivity { old.add(WeakReference(it)) }
                scenario.recreate()
                awaitConsentButton()
            }
            await("旧 Activity 尚未释放") {
                instrumentation.waitForIdleSync()
                Runtime.getRuntime().gc()
                System.runFinalization()
                old.all { it.get() == null }
            }
            scenario.onActivity { it.finish() }
            await("首页未销毁") { scenario.state == Lifecycle.State.DESTROYED }
        }
    }

    @androidx.annotation.RequiresApi(29)
    private fun awaitConsentButton() {
        val label = context.getString(R.string.privacy_consent_accept)
        // 独立 Dialog 窗口。直接读取合并语义树，避免测试时钟干预启动动画。
        fun enabled(node: SemanticsNode): Boolean {
            if (node.config.getOrNull(SemanticsProperties.Text)?.any { it.text == label } == true &&
                SemanticsActions.OnClick in node.config && SemanticsProperties.Disabled !in node.config &&
                !node.boundsInWindow.isEmpty
            ) return true
            return node.children.any(::enabled)
        }
        fun ready(view: View): Boolean = when (view) {
            is RootForTest -> enabled(view.semanticsOwner.rootSemanticsNode)
            is ViewGroup -> (0 until view.childCount).any { ready(view.getChildAt(it)) }
            else -> false
        }
        await("隐私弹窗按钮未就绪") {
            var visible = false
            instrumentation.runOnMainSync {
                visible = WindowInspector.getGlobalWindowViews().any { it.isShown && ready(it) }
            }
            visible
        }
    }

    @Test fun backgroundPlaybackAndRelease() {
        assumeTrue(context.packageName.endsWith(".startupcheck"))
        val file = File(context.cacheDir, "startup-silence.wav")
        val secondId = "two-${SystemClock.elapsedRealtimeNanos()}"
        try {
            // 8 kHz 单声道、16 位静音，避免依赖网络、媒体库权限或用户文件。
            val size = 8000 * 2 * 20
            file.writeBytes(ByteBuffer.allocate(44 + size).order(ByteOrder.LITTLE_ENDIAN).apply {
                put("RIFF".toByteArray()).putInt(36 + size).put("WAVEfmt ".toByteArray())
                putInt(16).putShort(1).putShort(1).putInt(8000).putInt(16000)
                putShort(2).putShort(16).put("data".toByteArray()).putInt(size)
            }.array())
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                lateinit var model: PlayerViewModel
                scenario.onActivity { activity ->
                    model = ViewModelProvider(activity, PlayerViewModel.Factory())[PlayerViewModel::class.java]
                    model.playMediaItems(listOf("one-$secondId", secondId).map { id ->
                        MediaItem.Builder().setMediaId(id).setUri(Uri.fromFile(file)).build()
                    })
                }
                await("首集未开始") { model.progress.value.currentPositionMs > 0 }
                scenario.onActivity { model.seekToNext() }
                await("切集失败") {
                    var second = false
                    scenario.onActivity { second = model.player.currentMediaItem?.mediaId == secondId }
                    second && model.progress.value.currentPositionMs > 0
                }
                scenario.onActivity { it.moveTaskToBack(true) }
                await("未进入后台") { scenario.state == Lifecycle.State.CREATED }
                val before = model.progress.value.currentPositionMs
                await("后台进度停止") { model.progress.value.currentPositionMs > before + 500 }
                assertTrue(serviceRunning())
                scenario.onActivity { it.finish() }
                await("未退出播放界面") { scenario.state == Lifecycle.State.DESTROYED }
            }
            await("页面销毁后服务仍存活") { !serviceRunning() }
            await("退场进度未保存") {
                runBlocking { (AppContainer.getPlayerRepository().getPlaybackPosition(secondId) ?: 0L) > 0L }
            }
        } finally {
            file.delete()
        }
    }

    @Suppress("DEPRECATION")
    private fun serviceRunning() = context.getSystemService(ActivityManager::class.java)
        .getRunningServices(Int.MAX_VALUE).any { it.service.className == PlaybackService::class.java.name }

    private fun await(message: String, ready: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + 10_000
        while (!ready()) {
            check(SystemClock.uptimeMillis() < deadline) { message }
            SystemClock.sleep(100)
        }
    }
}
