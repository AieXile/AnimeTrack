package com.aiexile.animetrack.data.sync

import com.aiexile.animetrack.data.network.AniChClient
import com.aiexile.animetrack.data.network.AniChLoginException
import com.aiexile.animetrack.model.AnimeStatus
import kotlinx.coroutines.runBlocking
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AniChClientTest {
    @Test
    fun mapsAllThreeGroupsAndLoadsEveryPage() = runBlocking {
        val requested = mutableListOf<String>()
        val client = client { request ->
            val path = request.url.encodedPath
            requested += path
            if (path == "/login") {
                assertEquals("10,1,55,18,1,120", (request.body as FormBody).value(0))
                return@client loginReply
            }
            assertTrue(request.header("_").orEmpty().startsWith("10,1,116,18,"))
            val page = request.url.queryParameter("page")!!.toInt()
            when (path) {
                "/bangumi/history" -> """{"error":false,"body":{"data":[
                    {"id":1,"ep":4,"progress":81,"date":1796833024000},
                    {"id":2,"ep":"4.5","progress":0,"date":1796833024000},
                    {"id":3,"ep":9,"progress":-1,"date":1796833024000}
                ]}}""".encodeToByteArray()
                "/action/collect/wish" -> collection(page, total = 2, id = page, next = page == 1)
                "/action/collect/watch" -> collection(page, total = 1, id = 3)
                else -> collection(page, total = 1, id = 4)
            }
        }

        val results = client.fetchCollection("7", "x")

        assertEquals(listOf(1L, 2L, 3L, 4L), results.entries.map { it.id })
        assertEquals(
            listOf(AnimeStatus.PLANNED, AnimeStatus.PLANNED, AnimeStatus.WATCHING, AnimeStatus.COMPLETED),
            results.entries.map { it.status }
        )
        assertEquals(6, requested.size)
        val resumes = requireNotNull(results.resumes)
        assertEquals("4", resumes.getValue(1L).episode)
        assertEquals(81L, resumes.getValue(1L).positionSeconds)
        assertEquals("4.5", resumes.getValue(2L).episode)
        assertEquals(setOf(1L, 2L), resumes.keys)
    }

    @Test
    fun doesNotLoseCollectionWhenCloudHistoryFails() = runBlocking {
        val client = client { request ->
            when (request.url.encodedPath) {
                "/login" -> loginReply
                "/bangumi/history" -> """{"error":true}""".encodeToByteArray()
                "/action/collect/wish" -> collection(1, total = 1, id = 1)
                else -> """{"error":false,"body":{"page":1,"next":false,"total":0,"data":[]}}"""
                    .encodeToByteArray()
            }
        }
        val result = client.fetchCollection("7", "x")
        assertEquals(listOf(1L), result.entries.map { it.id })
        assertEquals(null, result.resumes)
    }

    @Test
    fun incompleteGroupRejectsTheWholeFetch() = runBlocking {
        val client = client { request ->
            if (request.url.encodedPath == "/login") loginReply else collection(1, total = 2, id = 1)
        }

        val error = runCatching { client.fetchCollection("7", "x") }.exceptionOrNull()

        assertTrue(error is IOException)
    }

    @Test
    fun jsonLoginRejectionDoesNotFetchCollections() = runBlocking {
        val client = client { request ->
            assertEquals("/login", request.url.encodedPath)
            """{"error":true,"message":"密码错误","body":{}}""".encodeToByteArray()
        }

        val error = runCatching { client.fetchCollection("7", "x") }.exceptionOrNull()

        assertTrue(error is AniChLoginException)
    }

    @Test
    fun fetchesPublicDetailsWithoutSessionAndKeepsSuccessfulEntries() = runBlocking {
        val client = client { request ->
            assertEquals(null, request.header("_"))
            when (request.url.encodedPath) {
                "/bangumi/detail/10" -> """
                    {"id":10,"airdate":1795622400000,"episode":7,"episodes_total":12,
                    "status":"standard","overview":" 示例简介 ","image":"https://example.org/cover.png"}
                """.trimIndent().encodeToByteArray()
                else -> """{"id":99}""".encodeToByteArray()
            }
        }

        val details = client.fetchMetadata(listOf(10L, 11L))
        assertEquals(setOf(10L), details.keys)
        val detail = details.getValue(10L)
        assertEquals(7, detail.airedEpisodes)
        assertEquals(12, detail.totalEpisodes)
        assertEquals("示例简介", detail.summary)
        assertEquals("https://example.org/cover.png", detail.coverUrl)
        assertTrue(!detail.airDate.isNullOrBlank())
    }

    private fun client(reply: (Request) -> ByteArray): AniChClient {
        val http = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").body(reply(request).toResponseBody()).build()
        }.build()
        return AniChClient(http)
    }

    private fun collection(page: Int, total: Int, id: Int, next: Boolean = false): ByteArray =
        """{"error":false,"body":{"page":$page,"next":$next,"total":$total,
            "data":[{"id":$id,"title":"示例","episode":9,"episodes_total":12}]}}""".encodeToByteArray()

    private val loginReply = byteArrayOf(26, 3, 18, 1, 116)
}
