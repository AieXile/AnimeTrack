package com.aiexile.animetrack.data

import android.content.Context
import androidx.room.withTransaction
import com.aiexile.animetrack.BuildConfig
import com.aiexile.animetrack.R
import com.aiexile.animetrack.data.network.BangumiApiService
import com.aiexile.animetrack.data.network.BangumiSearchResponse
import com.aiexile.animetrack.model.Anime
import com.google.gson.Gson
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.aiexile.animetrack.model.AnimeStatus
import java.io.File

/** 只在隔离包的准备阶段运行，避免把造数、图片写入和同步任务计入冷启动。 */
internal object BenchmarkFixture {
    private const val PREFIX = "Profile Sample "

    suspend fun prepare(context: Context, database: AnimeDatabase, count: Int) {
        check(BuildConfig.BENCHMARK_MODE && context.packageName.endsWith(".benchmark"))
        require(count in setOf(100, 1_000, 5_000, 10_000))
        // 在实际经过 R8 的 APK 中解析 suspend 签名和嵌套泛型，不调用外网。
        Retrofit.Builder().baseUrl("https://example.invalid/")
            .addConverterFactory(GsonConverterFactory.create())
            .validateEagerly(true).build().create(BangumiApiService::class.java)
        val sample = Gson().fromJson("""{"data":[{"id":42,"name":"sample"}]}""", BangumiSearchResponse::class.java)
        check(sample.data.single().id == 42)
        val dao = database.animeDao()
        // 同一张项目内置 WebP 使用独立路径，模拟滚动时不同的 Coil 缓存键。
        val directory = File(context.filesDir, "benchmark-covers").apply { mkdirs() }
        val bytes = context.resources.openRawResource(R.drawable.my_avatar).use { it.readBytes() }
        val covers = List(minOf(count, 256)) { index ->
            File(directory, "$index.webp").apply {
                if (length() != bytes.size.toLong()) writeBytes(bytes)
            }.absolutePath
        }
        val rows = (1..count).map { index ->
            val season = (index % 10).takeIf { it in 1..3 }
            Anime(
                title = PREFIX + index.toString().padStart(5, '0'),
                totalEpisodes = 12, watchedEpisodes = index % 12,
                status = AnimeStatus.entries[index % AnimeStatus.entries.size],
                rating = (6 + index % 4).toFloat(), notes = "",
                startDate = 1_700_000_000_000L + index,
                coverUrl = covers[(index - 1) % covers.size],
                seriesKey = season?.let { "sample-${index / 10}" }, seasonNumber = season
            )
        }
        database.withTransaction {
            val existing = dao.getAllAnimesList()
            check(existing.all { it.title.startsWith(PREFIX) }) { "采集库含非样本数据，停止准备" }
            if (existing.size == count && existing.all { it.coverUrl != null }) return@withTransaction
            dao.deleteAllAnimes()
            dao.insertAnimes(rows)
        }
    }
}
