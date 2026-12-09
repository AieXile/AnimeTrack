package com.aiexile.animetrack.model

import androidx.compose.runtime.Immutable

/** AniCh 云端单番最近一次播放的位置，集号可包含小数。 */
@Immutable
data class AniChResume(
    val episode: String,
    val positionSeconds: Long,
    val updatedAt: Long
) {
    fun isNewerThan(previous: AniChResume?): Boolean =
        previous == null || updatedAt > previous.updatedAt
}
