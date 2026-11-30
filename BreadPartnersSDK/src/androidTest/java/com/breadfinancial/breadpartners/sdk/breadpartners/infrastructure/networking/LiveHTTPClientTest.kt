//------------------------------------------------------------------------------
//  File:          LiveHTTPClientTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//   2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.networking

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.device.DeviceInformationProvider
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPDataLoading
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPMethod
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPResponse
import com.breadfinancial.breadpartners.sdk.core.models.BreadPartnerEvent
import com.breadfinancial.breadpartners.sdk.utilities.Constants
import com.breadfinancial.breadpartners.sdk.utilities.Logger
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.net.URL

@RunWith(AndroidJUnit4::class)
class LiveHTTPClientTest {
    private class HTTPDataLoadingSpy(
        private val response: HTTPResponse,
    ) : HTTPDataLoading {
        var request: HTTPRequest? = null

        override suspend fun data(request: HTTPRequest): HTTPResponse {
            this.request = request
            return response
        }
    }

    private val url = URL("https://example.com/api")
    private val responseBody = "{\"ok\":true}"

    private var originalLoggingEnabled = true
    private var originalCallback: ((BreadPartnerEvent) -> Unit?)? = null

    @Before
    fun saveLoggerState() {
        originalLoggingEnabled = Logger.loggingEnabled
        originalCallback = Logger.callback
    }

    @After
    fun restoreLoggerState() {
        Logger.loggingEnabled = originalLoggingEnabled
        Logger.callback = originalCallback
    }

    private fun jsonSession() =
        HTTPDataLoadingSpy(
            HTTPResponse(
                statusCode = 200,
                headers = mapOf("Content-Type" to listOf("application/json")),
                contentType = "application/json",
                body = responseBody,
            ),
        )

    private fun client(session: HTTPDataLoadingSpy) = LiveHTTPClient(session)

    private fun request(
        headers: Map<String, String> = emptyMap(),
        cookies: String? = null,
        body: ByteArray? = null,
    ) = HTTPRequest(
        url = url,
        method = HTTPMethod.PUT,
        headers = headers,
        cookies = cookies,
        body = body,
    )

    @Test
    fun requestSendsHTTPFieldsAndPreservesCallerHeaders() {
        val session = jsonSession()
        val body = "{\"value\":42}".toByteArray()

        val result = runBlocking {
            client(session).request(
                request(
                    headers = mapOf(
                        "X-Test" to "value",
                        "Content-Type" to "text/plain",
                    ),
                    cookies = "session=abc",
                    body = body,
                ),
            )
        }

        assertEquals(responseBody, result)
        val captured = session.request!!
        assertEquals(url, captured.url)
        assertEquals(HTTPMethod.PUT, captured.method)
        assertEquals("value", captured.headers["X-Test"])
        assertEquals("text/plain", captured.headers["Content-Type"])
        assertEquals("session=abc", captured.headers["Cookie"])
        assertArrayEquals(body, captured.body)
        assertEquals(Constants.headerOriginValue, captured.headers[Constants.headerOriginKey])
        assertEquals(Constants.headerPlatformValue, captured.headers[Constants.headerPlatformKey])
        assertEquals(DeviceInformationProvider.userAgent, captured.headers[Constants.headerUserAgentKey])
    }

    @Test
    fun requestLogsRequestAndResponseWhenLoggingIsEnabled() {
        val session = jsonSession()
        val messages = mutableListOf<String>()
        Logger.loggingEnabled = true
        Logger.callback = { event ->
            if (event is BreadPartnerEvent.OnSDKEventLog) messages += event.log.toString()
        }

        runBlocking { client(session).request(request()) }

        assertTrue(messages.any { it.contains("Request Details") })
        assertTrue(messages.any { it.contains("Response Details") })
    }
}
