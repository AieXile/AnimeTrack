package com.aiexile.animetrack.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.aiexile.animetrack.util.coverImageRequestForList

/** 卡片只创建一次请求，磁盘访问在 Coil 中完成。保留外层的共享元素和圆角裁剪。 */
@Composable
internal fun AnimeCardCover(
    coverUrl: String?,
    title: String,
    modifier: Modifier = Modifier,
    crossfade: Boolean = false
) {
    if (coverUrl.isNullOrBlank()) {
        EmptyCoverPlaceholder(modifier, RectangleShape)
        return
    }
    val context = LocalContext.current
    val request = remember(context, coverUrl, crossfade) {
        val base = coverImageRequestForList(context, coverUrl)
        if (crossfade) base.newBuilder().crossfade(true).build() else base
    }
    var failed by remember(request) { mutableStateOf(false) }
    if (failed) {
        EmptyCoverPlaceholder(modifier, RectangleShape)
    } else {
        AsyncImage(
            model = request,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().then(modifier),
            onError = { failed = true }
        )
    }
}
