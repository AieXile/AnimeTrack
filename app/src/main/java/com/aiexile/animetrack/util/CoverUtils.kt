package com.aiexile.animetrack.util

import android.content.Context
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.aiexile.animetrack.data.network.BangumiImageUrlResolver
import com.aiexile.animetrack.model.AnimeStatus
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * 将 coverUrl 转换为 Coil 可加载的模型号。
 *
 * 数据库中存储的本地封面路径是裸绝对路径（如 /data/data/.../files/anime_covers/12345.jpg），
 * Coil 的 String→Uri→Fetcher 链路无法处理 scheme 为 null 的裸路径，
 * 需要转为 File 对象才能由 FileFetcher 正确加载。
 *
 * 防御性判空：空串脏数据与本地文件缺失（清理工具误删 filesDir）均返回 null，
 * 使调用方走占位图分支而非加载失败空白。
 */
fun resolveCoverModel(coverUrl: String?): Any? {
    val model = coverRequestData(coverUrl)
    return if (model is File && (!model.exists() || model.length() == 0L)) null else model
}

/** 仅转换路径。列表组合时不读取文件系统，缺失和损坏交由 Coil 异步回报。 */
private fun coverRequestData(coverUrl: String?): Any? {
    if (coverUrl.isNullOrBlank()) return null
    return if (coverUrl.startsWith("/") || coverUrl.startsWith("file://")) {
        File(coverUrl.removePrefix("file://"))
    } else {
        // lain.bgm.tv 走「镜像开启 → 自有服务器反代；关闭 → wsrv.nl」
        BangumiImageUrlResolver.resolve(coverUrl)
    }
}

/**
 * 生成稳定的封面内存缓存 key。
 *
 * 列表卡片与详情页共用同一 key，使详情页在共享元素转场时能以内存缓存图作占位，
 * 消除首帧空白导致的封面闪烁。
 */
fun coverMemoryCacheKey(coverUrl: String?): String? {
    if (coverUrl.isNullOrBlank()) return null
    return "cover_$coverUrl"
}

/**
 * 构建列表/详情页封面加载用的 [ImageRequest]，统一处理本地文件与网络图片的缓存策略。
 *
 * 缓存策略：
 * - 本地 File（由 [com.aiexile.animetrack.data.network.CoverDownloader] 持久化到
 *   `filesDir/anime_covers/`）：禁用 Coil diskCache，避免与 CoverDownloader 自管理目录
 *   形成双份存储；仅用内存缓存加速列表滑动。
 * - 网络 URL：走 Coil diskCache（`cacheDir/image_cache/`）。
 *
 */
fun coverImageRequestForList(context: Context, coverUrl: String?): ImageRequest {
    val model = coverRequestData(coverUrl)
    val isLocalFile = model is File
    return ImageRequest.Builder(context)
        .data(model)
        .memoryCacheKey(coverMemoryCacheKey(coverUrl))
        .placeholderMemoryCacheKey(coverMemoryCacheKey(coverUrl))
        .apply {
            if (isLocalFile) {
                diskCachePolicy(CachePolicy.DISABLED)
            }
        }
        .build()
}

/**
 * 根据开播日期、完结日期和总集数判断番剧是否已完结。
 *
 * 判定逻辑（优先级从高到低）：
 * 0. 用户手动覆盖（airingStatusOverride != null）→ 直接返回该值的反义
 *    （override=true 表示强制连载中 → isFinished=false；override=false 表示强制已完结 → isFinished=true）
 * 1. 状态为 COMPLETED → 已完结
 * 2. 有 airEndDate（来自 Bangumi infobox「播放结束」）且今天 ≥ airEndDate → 已完结
 * 3. 缺少开播日期或总集数 → 未完结
 * 4. 当前日期距开播日期超过 (总集数+1) 周 → 已完结（兜底估算）
 *
 * airEndDate 是 Bangumi 在番剧完结后才填充的字段，是可靠信号；
 * 当 airEndDate 为 null（未拉取过详情 / 番剧尚未完结）时，回退到原估算算法。
 *
 * @param airingStatusOverride 用户手动覆盖的连载状态，null 表示自动判定。
 *        用于详情页编辑界面允许用户修正系统自动判定的完结状态，
 *        避免 refreshFinishStatus 等自动重算点覆盖用户修改。
 */
fun computeIsFinished(
    airDate: String?,
    totalEpisodes: Int,
    localStatus: AnimeStatus,
    airEndDate: String? = null,
    airingStatusOverride: Boolean? = null
): Boolean {
    // 用户手动覆盖优先级最高，跳过所有自动判定
    if (airingStatusOverride != null) return !airingStatusOverride

    if (localStatus == AnimeStatus.COMPLETED) return true

    // 优先用 Bangumi 的「播放结束」精确判定
    if (!airEndDate.isNullOrBlank()) {
        val endDate = parseAirDateToLocalDate(airEndDate)
        if (endDate != null && !LocalDate.now().isBefore(endDate)) {
            return true
        }
    }

    if (airDate == null || totalEpisodes <= 0) return false

    return try {
        // 兼容 UTC ISO 8601、yyyy-MM-dd、yyyy-MM（年月按 1 号）
        val startDate = parseAirDateToLocalDate(airDate) ?: return false
        val today = LocalDate.now()
        val diffWeeks = ChronoUnit.WEEKS.between(startDate, today)
        diffWeeks > (totalEpisodes + 1)
    } catch (e: Exception) {
        false
    }
}
