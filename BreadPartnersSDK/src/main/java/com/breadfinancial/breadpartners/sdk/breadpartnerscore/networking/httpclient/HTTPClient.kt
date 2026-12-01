//------------------------------------------------------------------------------
//  File:          HTTPClient.kt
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

import java.net.URL

enum class HTTPMethod(
    val value: String,
) {
    GET("GET"),
    POST("POST"),
    PUT("PUT"),
    DELETE("DELETE"),
    OPTIONS("OPTIONS"),
}

/**
 * Immutable description of an HTTP request.
 *
 * The caller is responsible for serializing [body].
 */
class HTTPRequest(
    val url: URL,
    val method: HTTPMethod,
    val headers: Map<String, String> = emptyMap(),
    val cookies: String? = null,
    val body: ByteArray? = null,
)

/**
 * Contract for performing HTTP requests. Returns the raw response body.
 */
interface HTTPClient {
    suspend fun request(request: HTTPRequest): String
}
