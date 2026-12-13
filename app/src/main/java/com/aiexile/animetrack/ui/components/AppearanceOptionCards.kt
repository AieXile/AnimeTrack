package com.aiexile.animetrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiexile.animetrack.data.ChromeStyle
import com.aiexile.animetrack.ui.components.chrome.LocalAdvancedBlurConfig
import com.aiexile.animetrack.ui.components.chrome.LocalTileEntering
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.icons.IconPack
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.shapes.Capsule
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/** 预览胶囊高 22dp / 真实胶囊高 54dp：折射半径按同一比例缩小 */
private const val GlassPreviewCapsuleScale = 22f / 54f

/**
 * 外观选项预览卡：供外观设置页与首次启动向导共用，
 * 展示图标风格与玻璃效果的可视化选项。
 */

/** 图标风格预览卡：标签在上左对齐，下方以指定 pack 的示例图标展示该风格的视觉语言（不随全局 LocalIconPack 变化） */
@Composable
fun IconPackPreviewCard(
    pack: IconPack,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .clip(SquircleShape(16.dp))
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                    shape = SquircleShape(16.dp)
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            IconPackPreviewContent(pack = pack)
        }
    }
}

/** 图标风格示例行：供外观设置页预览卡与首次启动向导共用，尺寸可缩放 */
@Composable
fun IconPackPreviewContent(
    pack: IconPack,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp
) {
    Row(
        modifier = modifier,
        // 调用方传 fillMaxSize 时（向导选项卡），图标组需在预览区内水平居中，而不是贴左
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(
            AppIcon.HOME,
            AppIcon.SEARCH,
            AppIcon.PLAY_ARROW,
            AppIcon.SETTINGS
        ).forEach { icon ->
            Icon(
                painter = painterResource(pack.resolve(icon)),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/** 玻璃效果预览卡：标签在上，下方预览展示该效果下悬浮胶囊的观感，选中态仅以外框标识 */
@Composable
fun GlassEffectPreviewCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    previewContent: @Composable () -> Unit
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .clip(SquircleShape(16.dp))
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                    shape = SquircleShape(16.dp)
                )
                .clickable(onClick = onClick)
        ) {
            previewContent()
        }
    }
}

/**
 * 界面风格预览：背景彩色内容条延伸至胶囊下方，
 * 三档均直接调用真实渲染库与唯一规格源，预览即实际导航栏观感：
 * - 标准：实色胶囊 + 细描边
 * - 高级模糊：haze 毛玻璃（参数取 [LocalAdvancedBlurConfig]，与真实胶囊一致）+ 描边
 * - 液态玻璃：kyant backdrop 真实折射（规格取 [liquidGlassSpec] 的 Capsule 档，半径按预览高度等比缩小）
 */
@Composable
fun GlassEffectPreviewContent(
    style: ChromeStyle,
    modifier: Modifier = Modifier,
    previewNavIcons: List<AppIcon> = defaultPreviewNavIcons,
    backdropContent: @Composable () -> Unit = { GlassPreviewBackground() }
) {
    val colorScheme = MaterialTheme.colorScheme
    // 展开时只画同尺寸的静态胶囊，进入后按实际配置启用折射和模糊。
    when (if (LocalTileEntering.current()) ChromeStyle.STANDARD else style) {
        ChromeStyle.LIQUID_GLASS -> {
            val spec = liquidGlassSpec(LiquidGlassKind.Capsule)
            val backdrop = rememberLayerBackdrop()
            Box(modifier = modifier.fillMaxSize()) {
                // 背景层：登记为折射采样源
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colorScheme.surfaceContainerHigh)
                        .layerBackdrop(backdrop)
                ) {
                    backdropContent()
                }
                // 液态玻璃胶囊：胶囊尺寸按真实 54dp 等比缩到 22dp
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .fillMaxWidth(0.86f)
                        .height(22.dp)
                        .drawBackdrop(
                            backdrop = backdrop,
                            shape = { Capsule() },
                            effects = {
                                if (spec.saturation != 1f) colorControls(saturation = spec.saturation)
                                if (spec.blurRadius > 0.dp) blur(spec.blurRadius.toPx())
                                if (spec.lensRefractionHeight > 0.dp) {
                                    lens(
                                        spec.lensRefractionHeight.toPx() * GlassPreviewCapsuleScale,
                                        spec.lensRefractionAmount.toPx() * GlassPreviewCapsuleScale,
                                        depthEffect = spec.lensDepthEffect
                                    )
                                }
                            },
                            onDrawSurface = { drawRect(spec.containerColor) }
                        ),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassPreviewTabs(icons = previewNavIcons)
                }
            }
        }
        ChromeStyle.HAZE -> {
            val hazeState = rememberHazeState()
            Box(modifier = modifier.fillMaxSize()) {
                // 背景层：登记为毛玻璃采样源
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colorScheme.surfaceContainerHigh)
                        .hazeSource(state = hazeState)
                ) {
                    backdropContent()
                }
                // 毛玻璃胶囊：与真实胶囊同参数，同款 0.5dp 描边
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .fillMaxWidth(0.86f)
                        .height(22.dp)
                        .then(
                            advancedHazeEffect(
                                hazeState,
                                LocalAdvancedBlurConfig.current,
                                CircleShape
                            )
                        )
                        .border(
                            0.5.dp,
                            colorScheme.outlineVariant.copy(alpha = 0.4f),
                            CircleShape
                        ),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassPreviewTabs(icons = previewNavIcons)
                }
            }
        }
        else -> {
            // 标准：实色胶囊
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(colorScheme.surfaceContainerHigh)
            ) {
                backdropContent()
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .fillMaxWidth(0.86f)
                        .height(22.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceContainer)
                        .border(
                            0.5.dp,
                            colorScheme.outlineVariant.copy(alpha = 0.4f),
                            CircleShape
                        ),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassPreviewTabs(icons = previewNavIcons)
                }
            }
        }
    }
}

/** 玻璃效果预览背景：底色上的多彩内容条，延伸至胶囊下方供模糊/折射采样 */
@Composable
private fun GlassPreviewBackground(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(7.dp)
                .clip(SquircleShape(3.5.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colorScheme.primary.copy(alpha = 0.75f),
                            colorScheme.primary.copy(alpha = 0.25f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(6.dp)
                .clip(SquircleShape(3.dp))
                .background(colorScheme.tertiary.copy(alpha = 0.45f))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(6.dp)
                .clip(SquircleShape(3.dp))
                .background(colorScheme.onSurface.copy(alpha = 0.18f))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(6.dp)
                .clip(SquircleShape(3.dp))
                .background(colorScheme.secondary.copy(alpha = 0.4f))
        )
    }
}

/** 预览底部导航的默认图标：与默认开启的页签一致 */
private val defaultPreviewNavIcons = listOf(
    AppIcon.HOME,
    AppIcon.CALENDAR_VIEW_DAY,
    AppIcon.CALENDAR_CLOCK,
    AppIcon.SETTINGS
)

/** 按用户实际开启的页签生成预览导航图标（首页与设置恒显示）。 */
fun previewNavIcons(
    showFavorites: Boolean,
    showTimeline: Boolean,
    showSchedule: Boolean
): List<AppIcon> = buildList {
    add(AppIcon.HOME)
    if (showFavorites) add(AppIcon.FAVORITE)
    if (showTimeline) add(AppIcon.CALENDAR_VIEW_DAY)
    if (showSchedule) add(AppIcon.CALENDAR_CLOCK)
    add(AppIcon.SETTINGS)
}

/** 玻璃效果预览胶囊内的导航图标：首项主色，其余半透明 */
@Composable
private fun GlassPreviewTabs(icons: List<AppIcon>) {
    val colorScheme = MaterialTheme.colorScheme
    icons.forEachIndexed { index, icon ->
        Icon(
            painter = rememberAppIconPainter(icon),
            contentDescription = null,
            tint = if (index == 0) colorScheme.primary
            else colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(10.dp)
        )
    }
}
