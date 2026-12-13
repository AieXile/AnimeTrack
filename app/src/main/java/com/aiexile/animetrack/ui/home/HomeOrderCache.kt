package com.aiexile.animetrack.ui.home

import com.aiexile.animetrack.data.ListSortMode
import com.aiexile.animetrack.model.Anime
import com.aiexile.animetrack.model.AnimeStatus
import com.aiexile.animetrack.util.isAirDateInFuture
import com.aiexile.animetrack.util.titleSortKey
import java.time.LocalDate

/**
 * 手动排序模式的排序键：置顶优先 → 未参与排序的新条目（manualOrder 为 null）在最前 →
 * 已设位置条目按 manualOrder 升序 → 最近修改时间降序兜底。
 *
 * 新条目（手动添加 / 同步新增 / 备份恢复）从不写 manualOrder：若按 Int.MAX_VALUE
 * 排在末尾，会全部沉到最后一页；这里把「未设位置」视为最新条目，排在置顶区之后、
 * 手动区之前，同组按 lastProgressAt 降序（最近添加的在最上面）。
 * 已设位置条目不再跟随 lastProgressAt 自动重排（顺序完全由拖拽结果决定）。
 */
internal val manualOrderComparator: Comparator<Anime> =
    compareBy<Anime> { !it.isPinned }
        .thenBy { it.manualOrder != null }
        .thenBy { it.manualOrder ?: 0 }
        .thenByDescending { it.lastProgressAt ?: it.startDate ?: Long.MIN_VALUE }

/** 自动排序区块：enum 声明顺序即列表里的区块顺序 */
internal enum class AutoSortBlock(val displayName: String) {
    WATCHING("正在观看"),
    PLANNED("计划观看"),
    UNAIRED("未放送"),
    COMPLETED("已看完"),
    DROPPED("已弃番")
}

/**
 * 判定番剧所属区块：
 * - 已看完 / 已弃番 按状态归类（即使放送日期在未来也仍属对应状态，避免状态「消失」）；
 * - 其余条目尚未开播 → 未放送（详情页对未放送番剧隐藏状态组件，等待区不能混进在追段）；
 * - 否则按 正在观看 / 计划观看。
 *
 * 用 [isAirDateInFuture] 而非 isUnaired：无放送日期的条目不算未放送，与「未放送」筛选一致。
 */
internal fun Anime.autoSortBlock(): AutoSortBlock = when {
    status == AnimeStatus.COMPLETED -> AutoSortBlock.COMPLETED
    status == AnimeStatus.DROPPED -> AutoSortBlock.DROPPED
    isAirDateInFuture(airDate) -> AutoSortBlock.UNAIRED
    status == AnimeStatus.PLANNED -> AutoSortBlock.PLANNED
    else -> AutoSortBlock.WATCHING
}

/** 「最近修改」时间：添加番剧 / 改进度 / 改状态都会刷新 [Anime.lastProgressAt]，旧数据回退 startDate */
internal fun Anime.recentModifiedAt(): Long? = lastProgressAt ?: startDate

/** 仅由首页排序流串行使用。Room 输入按 id 降序，同键也按此顺序打破平局。 */
internal class HomeOrderCache {
    private var previous = emptyList<Anime>()
    private var ordered = emptyList<Anime>()
    private var mode: ListSortMode? = null
    private var date: LocalDate? = null

    fun sort(rows: List<Anime>, requested: ListSortMode): List<Anime> {
        val today = LocalDate.now()
        val result = if (mode == requested && date == today && previous.size == rows.size) {
            patch(rows, requested)
        } else null
        ordered = result ?: rebuild(rows, requested)
        previous = rows
        mode = requested
        date = today
        return ordered
    }

    // 只对小批修改做二分重插。增删、换筛选结果、批量同步和跨日都重建。
    private fun patch(rows: List<Anime>, mode: ListSortMode): List<Anime>? {
        val changed = mutableListOf<Anime>()
        for (i in rows.indices) {
            val row = rows[i]
            if (row.id != previous[i].id) return null
            if (row != previous[i]) {
                if (changed.size == 8) return null
                changed.add(row)
            }
        }
        if (changed.isEmpty()) return ordered
        val order = when (mode) {
            ListSortMode.MANUAL -> manualOrderComparator
            ListSortMode.TITLE_ALPHABETICAL -> pinned.thenBy { titleSortKey(it.title) }
            ListSortMode.RECENT_PROGRESS -> pinned.thenBy { it.autoSortBlock() }.then(recent)
        }.thenByDescending { it.id }
        val next = ordered.toMutableList()
        for (row in changed) {
            val index = next.indexOfFirst { it.id == row.id }
            if (order.compare(next[index], row) == 0) next[index] = row
            else {
                next.removeAt(index)
                next.add(orderInsertionIndex(next, row, order), row)
            }
        }
        return next
    }

    private fun orderInsertionIndex(rows: List<Anime>, row: Anime, order: Comparator<Anime>) =
        -rows.binarySearch(row, order) - 1

    private val pinned = compareByDescending<Anime> { it.isPinned }
    private val recent = compareByDescending<Anime> {
        if (it.status == AnimeStatus.COMPLETED) it.finishDate ?: Long.MIN_VALUE else Long.MIN_VALUE
    }.thenByDescending { it.recentModifiedAt() ?: Long.MIN_VALUE }

    private fun rebuild(rows: List<Anime>, mode: ListSortMode): List<Anime> = when (mode) {
        ListSortMode.MANUAL -> rows.sortedWith(manualOrderComparator)
        ListSortMode.TITLE_ALPHABETICAL -> rows.map { it to titleSortKey(it.title) }
            .sortedBy { it.second }.map { it.first }.pinnedFirst()
        ListSortMode.RECENT_PROGRESS -> {
            val groups = rows.groupBy { it.autoSortBlock() }
            AutoSortBlock.entries.flatMap { groups[it].orEmpty().sortedWith(recent) }.pinnedFirst()
        }
    }
}
