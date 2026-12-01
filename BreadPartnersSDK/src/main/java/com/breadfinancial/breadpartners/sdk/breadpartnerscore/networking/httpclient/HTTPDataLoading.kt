//------------------------------------------------------------------------------
//  File:          HTTPDataLoading.kt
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

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection

/**
 * Raw transport-level response.
 */
class HTTPResponse(
    val statusCode: Int,
    val headers: Map<String, List<String>>,
    val contentType: String,
    val body: String,
)

/**
 * Transport abstraction used by [HTTPClient] implementations.
 * Allows a fake transport to be injected in tests.
 */
interface HTTPDataLoading {
    suspend fun data(request: HTTPRequest): HTTPResponse
}

/**
 * Default [HTTPDataLoading] backed by [HttpURLConnection].
 * Sends [HTTPRequest.headers] and [HTTPRequest.body] as provided.
 */
class HttpURLConnectionDataLoader(
    private val connectTimeoutMillis: Int = DEFAULT_TIMEOUT_MILLIS,
    private val readTimeoutMillis: Int = DEFAULT_TIMEOUT_MILLIS,
) : HTTPDataLoading {
    override suspend fun data(request: HTTPRequest): HTTPResponse =
        withContext(Dispatchers.IO) {
            val connection = request.url.openConnection() as HttpURLConnection
            try {
                connection.requestMethod = request.method.value
                connection.connectTimeout = connectTimeoutMillis
                connection.readTimeout = readTimeoutMillis
                request.headers.forEach { (key, value) ->
                    connection.setRequestProperty(key, value)
                }

                request.body?.let { bytes ->
                    connection.doOutput = true
                    connection.outputStream.use { it.write(bytes) }
                }

                val statusCode = connection.responseCode
                val stream = if (statusCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                val contentType = connection.contentType
                    ?: connection.getHeaderField("Content-Type")
                    ?: ""

                HTTPResponse(
                    statusCode = statusCode,
                    headers = connection.headerFields.filterKeys { it != null },
                    contentType = contentType,
                    body = body,
                )
            } finally {
                connection.disconnect()
            }
        }

    private companion object {
        const val DEFAULT_TIMEOUT_MILLIS = 30_000
    }
}
