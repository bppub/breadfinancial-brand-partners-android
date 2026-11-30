//------------------------------------------------------------------------------
//  File:          HttpURLConnectionHTTPClient.kt
//  Author(s):     Bread Financial
//  Date:          27 November 2026
//
//  Descriptions:  This file is part of the BreadPartnersSDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------
package com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient
import com.breadfinancial.breadpartners.sdk.utilities.Logger
import org.json.JSONObject

/** Non-2xx HTTP response. */
class HTTPError(
    val statusCode: Int,
    message: String,
) : Exception(message)

/** 2xx response whose content type is not JSON. */
class InvalidContentTypeException(
    val contentType: String,
    val responseBody: String,
) : Exception("Server returned $contentType instead of JSON.")

/** Bot-protection (Incapsula) challenge that requires user interaction. */
class SecurityChallengeException(
    val htmlContent: String,
    val url: String,
) : Exception("Security challenge detected. User interaction required.")

/**
 * [HTTPClient] built on an injectable [HTTPDataLoading] transport.
 *
 * Header precedence: request headers override [defaultHeaders]; the cookie string
 * is always sent as the `Cookie` header.
 */
class HttpURLConnectionHTTPClient(
    private val dataLoader: HTTPDataLoading = HttpURLConnectionDataLoader(),
    private val defaultHeaders: suspend () -> Map<String, String> = { emptyMap() },
    private val logRequest: (HTTPRequest, Map<String, String>) -> Unit = { request, headers ->
        Logger.logRequestDetails(
            request.url.toString(),
            request.method.value,
            headers,
            request.body,
        )
    },
    private val logResponse: (HTTPRequest, HTTPResponse) -> Unit = { request, response ->
        Logger.logResponseDetails(
            request.url.toString(),
            response.statusCode,
            response.headers,
            response.body.toByteArray(),
        )
    },
) : HTTPClient {
    override suspend fun request(request: HTTPRequest): String {
        val headers = mutableMapOf("Content-Type" to "application/json")
        headers.putAll(defaultHeaders())
        headers.putAll(request.headers)
        if (!request.cookies.isNullOrEmpty()) {
            headers["Cookie"] = request.cookies
        }
        logRequest(request, headers)
        val response = dataLoader.data(
            HTTPRequest(
                url = request.url,
                method = request.method,
                headers = headers,
                cookies = request.cookies,
                body = request.body,
            ),
        )
        logResponse(request, response)
        if (response.statusCode !in 200..299) {
            throw HTTPError(response.statusCode, errorMessage(response.body))
        }
        if (!response.contentType.contains("application/json", ignoreCase = true)) {
            if (isChallenge(response.body)) {
                throw SecurityChallengeException(response.body, request.url.toString())
            }
            throw InvalidContentTypeException(response.contentType, response.body)
        }
        return response.body
    }

    private fun errorMessage(body: String): String {
        val jsonMessage = runCatching { JSONObject(body).optString("message") }
            .getOrNull()
            .orEmpty()
        return when {
            jsonMessage.isNotEmpty() -> jsonMessage
            body.isNotEmpty() -> body
            else -> "Message is blank"
        }
    }

    private fun isChallenge(body: String): Boolean = body.contains("_Incapsula_Resource") || body.contains("incap_ses")
}
