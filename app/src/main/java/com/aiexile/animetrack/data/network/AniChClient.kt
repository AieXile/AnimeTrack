package com.aiexile.animetrack.data.network

import com.aiexile.animetrack.BuildConfig
import com.aiexile.animetrack.model.AniChResume
import com.aiexile.animetrack.model.AnimeStatus
import com.aiexile.animetrack.util.cleanSummary
import com.aiexile.animetrack.util.formatDate
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.protobuf.CodedInputStream
import com.google.protobuf.CodedOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

data class AniChEntry(
    val id: Long,
    val title: String,
    val status: AnimeStatus?,
    val totalEpisodes: Int,
    val coverUrl: String?,
    val resume: AniChResume? = null
)

internal data class AniChCloudCollection(
    val entries: List<AniChEntry>,
    val resumes: Map<Long, AniChResume>?
)

internal class AniChLoginException : IOException()

internal data class AniChMetadata(
    val airDate: String?,
    val totalEpisodes: Int?,
    val airedEpisodes: Int?,
    val finished: Boolean,
    val summary: String?,
    val coverUrl: String?
)

/** Keep AniCh credentials out of the app's shared HTTP interceptors and redirects. */
internal class AniChClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(false)
        .followSslRedirects(false)
        .callTimeout(20, TimeUnit.SECONDS)
        .build(),
    private val origin: HttpUrl = "https://anich.sends.eu.org/".toHttpUrl()
) {
    suspend fun fetchCollection(account: String, password: String): AniChCloudCollection =
        withContext(Dispatchers.IO) {
            val token = login(account, password)
            val entries = linkedMapOf<Long, AniChEntry>()
            for ((category, status) in collectionStatuses) {
                var page = 1
                var total: Int? = null
                var count = 0
                var next: Boolean
                do {
                    ensureActive()
                    val url = origin.newBuilder().addPathSegments("action/collect/$category")
                        .addQueryParameter("page", page.toString()).build()
                    val response = request(url, token = sessionHeader(token))
                    val result = parsePage(response, page, status)
                    if (total == null) total = result.total
                    if (total != result.total) throw IOException("AniCh collection changed")
                    for (entry in result.entries) {
                        if (entries.putIfAbsent(entry.id, entry) != null) {
                            throw IOException("Duplicate AniCh entry")
                        }
                    }
                    count += result.entries.size
                    next = result.next
                    if (count > result.total || (next && result.entries.isEmpty())) {
                        throw IOException("Invalid AniCh pagination")
                    }
                    page++
                } while (next && page <= MAX_PAGES)
                if (next || count != total) throw IOException("Incomplete AniCh collection")
            }
            val resumes = try {
                fetchResumes(token)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                null
            }
            AniChCloudCollection(entries.values.toList(), resumes)
        }

    private suspend fun fetchResumes(token: String): Map<Long, AniChResume> {
        val resumes = linkedMapOf<Long, AniChResume>()
        for (page in 1..MAX_PAGES) {
            currentCoroutineContext().ensureActive()
            val url = origin.newBuilder().addPathSegments("bangumi/history")
                .addQueryParameter("page", page.toString()).build()
            val response = parseObject(request(url, token = sessionHeader(token)))
            if (response.get("error")?.asBoolean != false) throw IOException("AniCh history error")
            val body = response.getAsJsonObject("body") ?: throw IOException("Missing AniCh history")
            val recordedPage = body.readInt("page")
            if (recordedPage != null && recordedPage != page) throw IOException("Wrong AniCh history page")
            val records = body.getAsJsonArray("data") ?: throw IOException("Missing AniCh history entries")
            val previousCount = resumes.size
            for (record in records) {
                val item = record.takeIf { it.isJsonObject }?.asJsonObject ?: continue
                val id = item.get("id")?.decimalText()?.toLongOrNull()?.takeIf { it > 0 } ?: continue
                val resume = item.parseResume() ?: continue
                if (resume.isNewerThan(resumes[id])) resumes[id] = resume
            }
            // The current endpoint can return a complete body.data with no pagination flags.
            if (body.get("next")?.asBoolean != true) return resumes
            if (resumes.size == previousCount) throw IOException("AniCh history pagination did not advance")
        }
        throw IOException("Incomplete AniCh history")
    }

    private fun JsonObject.parseResume(): AniChResume? {
        val episode = get("ep")?.decimalText()?.takeIf { it.length <= 16 && episodePattern.matches(it) }
            ?.toBigDecimalOrNull()?.takeIf { it.signum() > 0 } ?: return null
        val seconds = get("progress")?.decimalText()?.toLongOrNull()
            ?.takeIf { it in 0..Long.MAX_VALUE / 1000 } ?: return null
        val timestamp = get("date")?.decimalText()?.toLongOrNull()?.takeIf { it > 0 } ?: return null
        return AniChResume(episode.stripTrailingZeros().toPlainString(), seconds, timestamp)
    }

    private fun sessionHeader(token: String): String =
        encodePair(token, (System.currentTimeMillis() + 60_000).toString(16))

    /** Public details do not need the account session. Keep each failed item independently retryable. */
    suspend fun fetchMetadata(ids: Collection<Long>): Map<Long, AniChMetadata> =
        withContext(Dispatchers.IO) {
            ids.distinct().chunked(3).flatMap { batch ->
                batch.map { id ->
                    async {
                        try {
                            id to fetchDetail(id)
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            null
                        }
                    }
                }.awaitAll().filterNotNull()
            }.toMap()
        }

    private fun fetchDetail(id: Long): AniChMetadata {
        val url = origin.newBuilder().addPathSegments("bangumi/detail").addPathSegment(id.toString()).build()
        val detail = parseObject(request(url))
        if (detail.get("id")?.decimalText()?.toLongOrNull() != id) {
            throw IOException("Wrong AniCh detail ID")
        }
        val status = detail.readText("status")
        val total = detail.readInt("episodes_total")?.takeIf { it > 0 } ?: 1.takeIf { status == "released" }
        val finished = status == "finale" || status == "released"
        val aired = if (finished && total != null) total else detail.readInt("episode")?.takeIf { it > 0 }
        val airDate = detail.get("airdate")?.decimalText()?.toLongOrNull()?.takeIf { it > 0 }
        return AniChMetadata(
            airDate = airDate?.let(::formatDate),
            totalEpisodes = total,
            airedEpisodes = aired?.let { if (total == null) it else it.coerceAtMost(total) },
            finished = finished,
            summary = detail.readText("overview")?.cleanSummary()?.trim()?.takeIf(String::isNotEmpty),
            coverUrl = detail.readText("image")?.takeIf { it.startsWith("https://") }
        )
    }

    private fun login(account: String, password: String): String {
        val form = FormBody.Builder().add("data", encodePair(account, password)).build()
        val url = origin.newBuilder().addPathSegment("login").build()
        val response = request(url, form = form)
        if (response.firstOrNull() == '{'.code.toByte()) {
            if (parseObject(response).get("error")?.asBoolean == true) throw AniChLoginException()
            throw IOException("Unexpected AniCh login response")
        }
        val input = CodedInputStream.newInstance(response)
        var session: String? = null
        while (!input.isAtEnd) {
            when (val tag = input.readTag()) {
                8 -> if (input.readBool()) throw AniChLoginException()
                26 -> session = readSession(input.readByteArray())
                else -> if (!input.skipField(tag)) throw IOException("Invalid AniCh login response")
            }
        }
        return session?.takeIf(String::isNotBlank) ?: throw IOException("Missing AniCh session")
    }

    private fun readSession(bytes: ByteArray): String? {
        val input = CodedInputStream.newInstance(bytes)
        while (!input.isAtEnd) {
            val tag = input.readTag()
            if (tag == 18) return input.readStringRequireUtf8()
            if (!input.skipField(tag)) break
        }
        return null
    }

    private fun request(url: HttpUrl, token: String? = null, form: FormBody? = null): ByteArray {
        val builder = Request.Builder().url(url)
            .header("User-Agent", "AnimeTrack/" + BuildConfig.VERSION_NAME)
            .header("Cache-Control", "no-store")
        if (token != null) builder.header("_", token)
        if (form != null) builder.post(form)
        return client.newCall(builder.build()).execute().use { response ->
            if (response.code == 401 || response.code == 403) throw AniChLoginException()
            if (!response.isSuccessful) throw IOException("AniCh HTTP " + response.code)
            val source = response.body?.source() ?: throw IOException("Empty AniCh response")
            if (source.request(MAX_RESPONSE_BYTES + 1)) throw IOException("AniCh response too large")
            source.readByteArray()
        }
    }

    private fun parsePage(raw: ByteArray, expectedPage: Int, status: AnimeStatus): CollectionPage {
        val response = parseObject(raw)
        if (response.get("error")?.asBoolean != false) throw IOException("AniCh collection error")
        val body = response.getAsJsonObject("body") ?: throw IOException("Missing AniCh collection")
        val total = body.readInt("total")?.takeIf { it >= 0 }
            ?: throw IOException("Invalid AniCh collection total")
        if (body.readInt("page") != expectedPage) throw IOException("Wrong AniCh page")
        val next = body.get("next")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }
            ?.asBoolean ?: throw IOException("Missing AniCh page boundary")
        val entries = body.getAsJsonArray("data") ?: throw IOException("Missing AniCh entries")
        return CollectionPage(total, next, entries.map { value ->
            val entry = value.asJsonObject
            val id = entry.get("id")?.decimalText()?.toLongOrNull()?.takeIf { it > 0 }
                ?: throw IOException("Invalid AniCh entry ID")
            val title = entry.readText("title")?.trim()?.takeIf(String::isNotEmpty)
                ?: throw IOException("Missing AniCh title")
            AniChEntry(
                id = id,
                title = title,
                status = status,
                totalEpisodes = entry.readInt("episodes_total")?.coerceAtLeast(0) ?: 0,
                coverUrl = entry.readText("image")?.takeIf { it.startsWith("https://") }
            )
        })
    }

    private fun parseObject(raw: ByteArray): JsonObject =
        JsonParser.parseString(raw.toString(Charsets.UTF_8)).asJsonObject

    private fun JsonObject.readText(key: String): String? = get(key)
        ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString

    private fun JsonObject.readInt(key: String): Int? = get(key)?.decimalText()?.toIntOrNull()

    private fun JsonElement.decimalText(): String? = takeIf { isJsonPrimitive }?.asString

    private data class CollectionPage(val total: Int, val next: Boolean, val entries: List<AniChEntry>)

    private companion object {
        const val MAX_PAGES = 250
        const val MAX_RESPONSE_BYTES = 2L * 1024 * 1024
        val episodePattern = Regex("[0-9]+(?:[.][0-9]+)?")
        val collectionStatuses = listOf(
            "wish" to AnimeStatus.PLANNED,
            "watch" to AnimeStatus.WATCHING,
            "watched" to AnimeStatus.COMPLETED
        )

        fun encodePair(first: String, second: String): String {
            val buffer = ByteArrayOutputStream()
            CodedOutputStream.newInstance(buffer).apply {
                writeString(1, first)
                writeString(2, second)
                flush()
            }
            return buffer.toByteArray().joinToString(",") { (it.toInt() and 0xff).toString() }
        }
    }
}
