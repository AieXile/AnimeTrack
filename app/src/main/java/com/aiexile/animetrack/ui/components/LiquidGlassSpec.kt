package com.aiexile.animetrack.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aiexile.animetrack.ui.theme.isAppDarkTheme
import com.hakim.liquify.Backdrop as LiquifyBackdrop
import com.hakim.liquify.GlassMaterial
import com.hakim.liquify.GlassRim
import com.hakim.liquify.GlassShadow
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.runtimeShaderEffect
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

/**
 * 液态玻璃渲染规格：底色（含透明度）+ 模糊 + 折射 + 饱和度 / 深度折射 / 自适应着色。
 *
 * 此前胶囊、悬浮 FAB、顶栏玻璃条各自手写 `vibrancy + blur + lens + drawRect(底色)`，
 * 参数分散在多个文件里，同一套「液态玻璃」开关下出现「导航栏更白、按钮更透」的
 * 观感分裂。此处收敛为唯一出处：所有玻璃消费方按 [LiquidGlassKind] 取规格，
 * 需要调整白度/磨砂感时只改 [liquidGlassSpec] 一处。
 */
@Immutable
data class LiquidGlassSpec(
    val containerColor: Color,
    val blurRadius: Dp,
    val lensRefractionHeight: Dp,
    val lensRefractionAmount: Dp,
    /** 背景饱和度倍数（1f = 不处理）；与旧 `vibrancy()` 的 1.5f 等价，可按场景分档 */
    val saturation: Float = 1.5f,
    /** lens 深度折射：给玻璃边缘做出厚度渐变；大面积玻璃有 RenderThread 崩溃风险，默认关闭 */
    val lensDepthEffect: Boolean = false,
    /** 按 backdrop 局部亮度自适应叠加深/浅底色（Android 13+ 生效）；大面积慎用 */
    val adaptiveTint: Boolean = false
)

/**
 * 玻璃使用场景（决定白度/磨砂强度）：
 * - [Capsule]：悬浮胶囊导航。54dp 高宽条，8dp 模糊 + 24dp 折射（开启深度折射做厚度感），
 *   参照 Kyant0 LiquidBottomTabs 示例，是整套液态玻璃的「白度基准」。
 * - [CapsuleCompanion]：「导航栏旁」的加号/回到顶部按钮。与胶囊同底色、同模糊
 *   （= 同白度），折射按 52dp 小面积收敛到 12dp，避免折射区互相重叠把按钮洗成色块。
 * - [Fab]：其余悬浮按钮（右下角 FAB / 顶栏搜索条与添加按钮）。保持轻模糊通透感，
 *   参照 Kyant0 LiquidButton 示例。
 * - [Bar]：状态栏玻璃条。细条不做折射（避免边缘畸变），只模糊 + 底色。
 * - [Menu]：设置项选项菜单卡片。独立成档：16dp 模糊 + 低底色（比毛玻璃档更透），
 *   不做折射与边缘高光——两者在大卡片上均触发真机 RenderThread 闪退（2026-10-20）。
 * - [Scrim]：导航栏四周的磨砂背板。底色更淡且不做饱和度处理
 *   （ColorFilterEffect 叠加在该层会触发 GPU 水平细线伪影）。
 */
enum class LiquidGlassKind { Capsule, CapsuleCompanion, Fab, Bar, Menu, Scrim }

/** 玻璃底色：胶囊 / 悬浮按钮共用（40% 白或 40% 近黑） */
private val SurfaceTintLight = Color(0xFFFAFAFA).copy(alpha = 0.4f)
private val SurfaceTintDark = Color(0xFF121212).copy(alpha = 0.4f)

/** 磨砂背板底色：比玻璃本体淡一档（30%），避免整片发白 */
private val ScrimTintLight = Color(0xFFFAFAFA).copy(alpha = 0.3f)
private val ScrimTintDark = Color(0xFF121212).copy(alpha = 0.3f)

/**
 * 菜单卡片底色：大面积浮层与「胶囊 / 按钮」不同——40% 白叠在白色设置页上会被洗成
 * 一块白板（模糊完全看不见），因此压到 22%（暗色 30%）：比毛玻璃档（40% tint +
 * 不透明底）更透，让「液态玻璃 vs 毛玻璃」两档拉开通透度差异。
 */
private val MenuTintLight = Color(0xFFFAFAFA).copy(alpha = 0.22f)
private val MenuTintDark = Color(0xFF121212).copy(alpha = 0.30f)

/**
 * 按场景取玻璃规格。[darkTheme] 需传应用内主题明暗（[isAppDarkTheme]），
 * 而非系统暗色，保证「应用暗色 ≠ 系统暗色」时底色同步切换。
 */
fun liquidGlassSpec(kind: LiquidGlassKind, darkTheme: Boolean): LiquidGlassSpec {
    val surface = if (darkTheme) SurfaceTintDark else SurfaceTintLight
    return when (kind) {
        LiquidGlassKind.Capsule -> LiquidGlassSpec(
            containerColor = surface,
            blurRadius = 8.dp,
            lensRefractionHeight = 24.dp,
            lensRefractionAmount = 24.dp,
            lensDepthEffect = true
        )

        LiquidGlassKind.CapsuleCompanion -> LiquidGlassSpec(
            containerColor = surface,
            blurRadius = 8.dp,
            lensRefractionHeight = 12.dp,
            lensRefractionAmount = 24.dp
        )

        LiquidGlassKind.Fab -> LiquidGlassSpec(
            containerColor = surface,
            blurRadius = 2.dp,
            lensRefractionHeight = 12.dp,
            lensRefractionAmount = 24.dp,
            saturation = 1.6f
        )

        LiquidGlassKind.Bar -> LiquidGlassSpec(
            containerColor = surface,
            blurRadius = 8.dp,
            lensRefractionHeight = 0.dp,
            lensRefractionAmount = 0.dp,
            adaptiveTint = true
        )

        LiquidGlassKind.Menu -> LiquidGlassSpec(
            containerColor = if (darkTheme) MenuTintDark else MenuTintLight,
            // 大卡片用比胶囊更强的模糊（16dp）：页面文字被糊成柔和的磨砂纹理。
            // 折射关闭：大卡片上开 lens(16,24) 真机打开弹层即 RenderThread 闪退
            // （2026-10-20 试验，单独 lens、已无 Highlight 仍崩），Menu 档与 Bar 同策略不做畸变
            blurRadius = 16.dp,
            lensRefractionHeight = 0.dp,
            lensRefractionAmount = 0.dp,
            saturation = 1.35f
        )

        LiquidGlassKind.Scrim -> LiquidGlassSpec(
            containerColor = if (darkTheme) ScrimTintDark else ScrimTintLight,
            blurRadius = 8.dp,
            lensRefractionHeight = 0.dp,
            lensRefractionAmount = 0.dp,
            // 不叠加 ColorFilter：vibrancy 的 ColorFilterEffect 在该层会触发 GPU 水平细线伪影
            saturation = 1f
        )
    }
}

/** 组合内取规格：跟随应用内主题明暗 */
@Composable
fun liquidGlassSpec(kind: LiquidGlassKind): LiquidGlassSpec =
    liquidGlassSpec(kind, isAppDarkTheme())

/** 将主工程的 kyant `Backdrop` 桥接为 `3bdul7akim/liquify` 所需的 `Backdrop`，复用现有 `navBackdrop`。 */
internal fun Backdrop.toLiquifyBackdrop(): LiquifyBackdrop = object : LiquifyBackdrop {
    override val isCoordinatesDependent: Boolean
        get() = this@toLiquifyBackdrop.isCoordinatesDependent

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?
    ) {
        with(this@toLiquifyBackdrop) {
            drawBackdrop(density = density, coordinates = coordinates, layerBlock = layerBlock)
        }
    }
}

/** 胶囊与导航栏旁添加按钮共用的 `Liquify` 融合材质，复用 `Capsule` 规格的底色、模糊与深度折射。 */
internal fun liquidGlassCapsuleMaterial(darkTheme: Boolean): GlassMaterial {
    val spec = liquidGlassSpec(LiquidGlassKind.Capsule, darkTheme)
    return GlassMaterial(
        blurRadius = spec.blurRadius,
        refractionHeight = spec.lensRefractionHeight,
        refractionAmount = spec.lensRefractionAmount,
        saturation = spec.saturation,
        tint = spec.containerColor,
        depthEffect = spec.lensDepthEffect,
        rim = GlassRim.Default,
        shadow = GlassShadow.Default,
        refractionBySize = true
    )
}

/**
 * 按 [spec] 渲染一块液态玻璃（采样 [backdrop] 内容 + 饱和度 + blur + lens + 底色）。
 *
 * 保留 kyant `drawBackdrop` 的默认边缘高光/外阴影（与改造前一致）；磨砂背板这类
 * 不需要高光的场景显式传 null。[layerBlock] 用于按压放大 / 拖拽形变等交互物理。
 *
 * 效果顺序遵循库文档的 `color filter ⇒ blur ⇒ lens`；[blurFirst] 是唯一例外（见下）。
 *
 * @param blurFirst 先模糊后调色。`blur` 只有在「非 Clamp 边缘」或「前面已有 RenderEffect」
 *   时才会申请采样 padding；先做 colorControls 会触发 padding，玻璃缓冲区因此比组件四周各多出
 *   一圈透明像素——贴屏幕边缘的通栏玻璃（主页顶栏/状态栏玻璃条）会把模糊核边缘的透明像素
 *   平均进结果，最外一圈变成半透明、看起来「没有模糊」。先 blur（Clamp、无 padding）后
 *   调色，缓冲区与组件等大，边缘按缓冲区边界 clamp，通栏玻璃边缘保持满强度模糊。
 */
internal fun Modifier.drawLiquidGlass(
    backdrop: Backdrop,
    shape: () -> Shape,
    spec: LiquidGlassSpec,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
    highlight: (() -> Highlight?)? = { Highlight.Default },
    shadow: (() -> Shadow?)? = { Shadow.Default },
    innerShadow: (() -> InnerShadow?)? = null,
    blurFirst: Boolean = false
): Modifier = drawBackdrop(
    backdrop = backdrop,
    shape = shape,
    effects = {
        if (blurFirst) {
            if (spec.blurRadius > 0.dp) blur(spec.blurRadius.toPx())
            if (spec.saturation != 1f) colorControls(saturation = spec.saturation)
        } else {
            if (spec.saturation != 1f) colorControls(saturation = spec.saturation)
            if (spec.blurRadius > 0.dp) blur(spec.blurRadius.toPx())
        }
        if (spec.adaptiveTint) adaptiveGlassTint(spec.containerColor)
        if (spec.lensRefractionHeight > 0.dp && spec.lensRefractionAmount > 0.dp) {
            lens(
                spec.lensRefractionHeight.toPx(),
                spec.lensRefractionAmount.toPx(),
                depthEffect = spec.lensDepthEffect
            )
        }
    },
    highlight = highlight,
    shadow = shadow,
    innerShadow = innerShadow,
    layerBlock = layerBlock,
    onDrawSurface = { drawRect(spec.containerColor) }
)

/**
 * 自适应亮度着色：按 backdrop 的局部亮度在浅/深底色之间插值，亮背景压深、暗背景提亮。
 *
 * 用来替代「一整块固定 alpha 的白/黑底色」——封面、海报这类高饱和背景上，
 * 固定 40% 白会把玻璃洗成一块白板，固定深色又会在亮页面上显脏。
 * 需要 AGSL 颜色 uniform（Android 13+），低版本库内自动跳过，退回固定底色。
 */
private const val AdaptiveGlassTintShader = """
uniform shader content;
layout(color) uniform half4 brightTint;
layout(color) uniform half4 darkTint;

half4 main(float2 coord) {
    half4 c = content.eval(coord);
    float lum = dot(float3(c.rgb), float3(0.2126, 0.7152, 0.0722));
    float t = smoothstep(0.30, 0.72, lum);
    half4 tintColor = mix(darkTint, brightTint, half(t));
    float3 tinted = mix(float3(c.rgb), float3(tintColor.rgb), float(tintColor.a));
    return half4(half3(tinted), c.a);
}
"""

/** 亮背景叠深色、暗背景叠浅色；强度由容器色明暗决定（浅色玻璃压得略重一点） */
private fun BackdropEffectScope.adaptiveGlassTint(containerColor: Color) {
    val lightContainer = containerColor.luminance() > 0.5f
    val brightTint = Color.Black.copy(alpha = if (lightContainer) 0.12f else 0.10f)
    val darkTint = Color.White.copy(alpha = if (lightContainer) 0.12f else 0.10f)
    // key 带上明暗分支：库按 key 缓存 shader，不同底色的玻璃不能共用同一份 uniform
    runtimeShaderEffect(
        if (lightContainer) "AdaptiveGlassTintLight" else "AdaptiveGlassTintDark",
        AdaptiveGlassTintShader,
        "content"
    ) {
        setColorUniform("brightTint", brightTint)
        setColorUniform("darkTint", darkTint)
    }
}
