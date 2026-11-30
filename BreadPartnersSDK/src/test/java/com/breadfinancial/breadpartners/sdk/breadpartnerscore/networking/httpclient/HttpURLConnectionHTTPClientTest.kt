//------------------------------------------------------------------------------
//  File:          HttpURLConnectionHTTPClientTest.kt
//  Author(s):     Bread Financial
//  Date:          30 November 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.makeHTTPResponse
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.HTTPDataLoadingSpy
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.LogCapture
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException
import java.net.URL

class HttpURLConnectionHTTPClientTest {
    private val url = URL("https://example.com/api")

    private fun client(
        spy: HTTPDataLoadingSpy,
        defaultHeaders: suspend () -> Map<String, String> = { emptyMap() },
        logRequest: (HTTPRequest, Map<String, String>) -> Unit = { _, _ -> },
        logResponse: (HTTPRequest, HTTPResponse) -> Unit = { _, _ -> },
    ) = HttpURLConnectionHTTPClient(spy, defaultHeaders, logRequest, logResponse)

    private fun post() = HTTPRequest(url = url, method = HTTPMethod.POST)

    private inline fun <reified T : Throwable> failure(spy: HTTPDataLoadingSpy): T {
        try {
            runBlocking { client(spy).request(post()) }
        } catch (e: Throwable) {
            assertTrue("Unexpected ${e::class.java}: $e", e is T)
            return e as T
        }
        fail("Expected request to throw")
        throw AssertionError()
    }

    @Test
    fun sendsHTTPFieldsWithCallerHeadersAndExplicitCookiePrecedence() {
        val spy = HTTPDataLoadingSpy(makeHTTPResponse())
        val client = client(
            spy,
            defaultHeaders = {
                mapOf(
                    "Content-Type" to "application/json",
                    "User-Agent" to "device",
                    "Origin" to "default",
                    "platform" to "android",
                )
            },
        )
        val body = """{"value":42}""".toByteArray()

        val result = runBlocking {
            client.request(
                HTTPRequest(
                    url = url,
                    method = HTTPMethod.PUT,
                    headers = mapOf(
                        "Content-Type" to "text/plain",
                        "User-Agent" to "caller",
                        "Origin" to "caller",
                        "Cookie" to "old",
                    ),
                    cookies = "session=abc",
                    body = body,
                ),
            )
        }

        assertEquals("""{"ok":true}""", result)
        val sent = spy.request!!
        assertEquals(url, sent.url)
        assertEquals(HTTPMethod.PUT, sent.method)
        assertArrayEquals(body, sent.body)
        assertEquals("text/plain", sent.headers["Content-Type"])
        assertEquals("caller", sent.headers["User-Agent"])
        assertEquals("caller", sent.headers["Origin"])
        assertEquals("android", sent.headers["platform"])
        assertEquals("session=abc", sent.headers["Cookie"])
    }

    @Test
    fun nilCookiesPreserveCallerCookieAndNilBody() {
        val spy = HTTPDataLoadingSpy(makeHTTPResponse())

        runBlocking {
            client(spy).request(
                HTTPRequest(url, HTTPMethod.GET, headers = mapOf("Cookie" to "caller-cookie")),
            )
        }

        val sent = spy.request!!
        assertNull(sent.body)
        assertEquals("caller-cookie", sent.headers["Cookie"])
        assertEquals("application/json", sent.headers["Content-Type"])
    }

    @Test
    fun emptyCookiesPreserveCallerCookie() {
        val spy = HTTPDataLoadingSpy(makeHTTPResponse())

        runBlocking {
            client(spy).request(
                HTTPRequest(url, HTTPMethod.GET, headers = mapOf("Cookie" to "caller-cookie"), cookies = ""),
            )
        }

        assertEquals("caller-cookie", spy.request!!.headers["Cookie"])
    }

    @Test
    fun acceptsSuccessfulStatusAndReturnsUnparsedJSONBody() {
        listOf(200, 204, 299).forEach { statusCode ->
            val spy = HTTPDataLoadingSpy(
                makeHTTPResponse(
                    body = "not decoded here",
                    statusCode = statusCode,
                    contentType = "application/json; charset=utf-8",
                ),
            )

            val result = runBlocking { client(spy).request(post()) }

            assertEquals("not decoded here", result)
        }
    }

    @Test
    fun acceptsJSONContentTypeCaseInsensitively() {
        val spy = HTTPDataLoadingSpy(makeHTTPResponse(contentType = "APPLICATION/JSON"))

        val result = runBlocking { client(spy).request(post()) }

        assertEquals("""{"ok":true}""", result)
    }

    @Test
    fun jsonContentTypeBypassesChallengeDetection() {
        val body = """{"message":"incap_ses"}"""
        val spy = HTTPDataLoadingSpy(makeHTTPResponse(body = body))

        val result = runBlocking { client(spy).request(post()) }

        assertEquals(body, result)
    }

    @Test
    fun httpStatusFailureUsesJSONMessageBeforeContentTypeChecks() {
        listOf(199, 300, 400, 500).forEach { statusCode ->
            val spy = HTTPDataLoadingSpy(
                makeHTTPResponse(body = """{"message":"declined"}""", statusCode = statusCode, contentType = ""),
            )

            val error = failure<HTTPError>(spy)

            assertEquals(statusCode, error.statusCode)
            assertEquals("declined", error.message)
        }
    }

    @Test
    fun httpStatusFailureFallsBackToResponseText() {
        listOf("declined", "[]", """{"other":"x"}""", """{"message":""}""").forEach { text ->
            val spy = HTTPDataLoadingSpy(makeHTTPResponse(body = text, statusCode = 500))

            val error = failure<HTTPError>(spy)

            assertEquals(500, error.statusCode)
            assertEquals(text, error.message)
        }
    }

    @Test
    fun httpStatusFailureWithEmptyBodyUsesBlankMessage() {
        val spy = HTTPDataLoadingSpy(makeHTTPResponse(body = "", statusCode = 500))

        val error = failure<HTTPError>(spy)

        assertEquals(500, error.statusCode)
        assertEquals("Message is blank", error.message)
    }

    @Test
    fun httpStatusFailureTakesPrecedenceOverChallengeDetection() {
        val html = "<html>incap_ses</html>"
        val spy = HTTPDataLoadingSpy(makeHTTPResponse(body = html, statusCode = 403, contentType = ""))

        val error = failure<HTTPError>(spy)

        assertEquals(403, error.statusCode)
        assertEquals(html, error.message)
    }

    @Test
    fun rejectsNonJSONContentTypeAndPreservesResponseBody() {
        listOf("text/html", "", "text/plain").forEach { contentType ->
            val text = "<html>Unavailable</html>"
            val spy = HTTPDataLoadingSpy(makeHTTPResponse(body = text, contentType = contentType))

            val error = failure<InvalidContentTypeException>(spy)

            assertEquals("Server returned $contentType instead of JSON.", error.message)
            assertEquals(contentType, error.contentType)
            assertEquals(text, error.responseBody)
        }
    }

    @Test
    fun challengePreservesHTMLAndOriginalRequestURL() {
        listOf("_Incapsula_Resource", "incap_ses").forEach { marker ->
            val html = "<html>$marker</html>"
            val spy = HTTPDataLoadingSpy(makeHTTPResponse(body = html, contentType = "text/html"))

            val error = failure<SecurityChallengeException>(spy)

            assertEquals("Security challenge detected. User interaction required.", error.message)
            assertEquals(html, error.htmlContent)
            assertEquals(url.toString(), error.url)
        }
    }

    @Test
    fun propagatesTransportFailureWithoutWrappingIt() {
        val expected = IOException("timed out")
        val spy = HTTPDataLoadingSpy(failure = expected)

        val error = failure<IOException>(spy)

        assertSame(expected, error)
        assertEquals(url, spy.request?.url)
    }

    @Test
    fun logsRequestAndResponseInOrderBeforeValidation() {
        listOf(200, 400).forEach { statusCode ->
            val spy = HTTPDataLoadingSpy(makeHTTPResponse(statusCode = statusCode))
            val log = LogCapture()
            val body = "request-body".toByteArray()
            val client = client(
                spy,
                defaultHeaders = {
                    log.record("headers")
                    mapOf("User-Agent" to "device")
                },
                logRequest = { request, headers ->
                    assertNull(spy.request)
                    assertEquals(url, request.url)
                    assertEquals(HTTPMethod.PUT, request.method)
                    assertArrayEquals(body, request.body)
                    assertEquals(
                        mapOf(
                            "Content-Type" to "application/json",
                            "User-Agent" to "device",
                            "Cookie" to "session=abc",
                        ),
                        headers,
                    )
                    log.record("request")
                },
                logResponse = { request, response ->
                    assertEquals(url, spy.request?.url)
                    assertEquals(url, request.url)
                    assertEquals(statusCode, response.statusCode)
                    assertEquals("application/json", response.contentType)
                    log.record("response")
                },
            )

            try {
                runBlocking {
                    client.request(HTTPRequest(url, HTTPMethod.PUT, cookies = "session=abc", body = body))
                }
                assertEquals(200, statusCode)
            } catch (e: HTTPError) {
                assertEquals(400, statusCode)
            }

            assertEquals(listOf("headers", "request", "response"), log.recordedMessages)
        }
    }

    @Test
    fun logsOnlyRequestForTransportFailure() {
        val spy = HTTPDataLoadingSpy(failure = IOException("cancelled"))
        val log = LogCapture()
        val client = client(
            spy,
            logRequest = { _, _ -> log.record("request") },
            logResponse = { _, _ -> log.record("response") },
        )

        assertThrows(IOException::class.java) {
            runBlocking { client.request(post()) }
        }

        assertEquals(listOf("request"), log.recordedMessages)
    }
}

