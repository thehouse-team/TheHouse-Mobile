package com.thehouse.app.data.image

import okhttp3.Request
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class D23MediaHttpClientTest {
    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun publicMediaHasNoAuthorization() {
        server.enqueue(MockResponse.Builder().code(200).body("webp").build())
        val client = ImageHttpClientFactory.create(
            apiBaseUrl = server.url("/").toString(),
            accessTokenProvider = { "secret-token" },
        )
        val url = server.url("/api/v1/media/abc?size=thumb")
        client.newCall(Request.Builder().url(url).build()).execute().use { assertEquals(200, it.code) }
        val recorded = server.takeRequest()
        assertNull(recorded.headers["Authorization"])
    }

    @Test
    fun privateMediaHasBearer() {
        server.enqueue(MockResponse.Builder().code(200).body("webp").build())
        val client = ImageHttpClientFactory.create(
            apiBaseUrl = server.url("/").toString(),
            accessTokenProvider = { "secret-token" },
        )
        val url = server.url("/api/v1/media/abc/private?size=thumb")
        client.newCall(Request.Builder().url(url).build()).execute().use { assertEquals(200, it.code) }
        val recorded = server.takeRequest()
        assertEquals("Bearer secret-token", recorded.headers["Authorization"])
    }

    @Test
    fun externalHostHasNoAuthorization() {
        val external = MockWebServer()
        external.start()
        external.enqueue(MockResponse.Builder().code(200).body("webp").build())
        val client = ImageHttpClientFactory.create(
            apiBaseUrl = server.url("/").toString(),
            accessTokenProvider = { "secret-token" },
        )
        val url = external.url("/api/v1/media/abc/private")
        client.newCall(Request.Builder().url(url).build()).execute().use { assertEquals(200, it.code) }
        val recorded = external.takeRequest()
        assertNull(recorded.headers["Authorization"])
        external.close()
    }
}
