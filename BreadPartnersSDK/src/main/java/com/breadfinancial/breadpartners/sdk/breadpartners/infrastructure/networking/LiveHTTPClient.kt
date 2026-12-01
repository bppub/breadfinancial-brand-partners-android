//------------------------------------------------------------------------------
//  File:          LiveHTTPClient.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.device.DeviceInformationProvider
import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.logging.Logger
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPDataLoading
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HttpURLConnectionDataLoader
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HttpURLConnectionHTTPClient
import com.breadfinancial.breadpartners.sdk.utilities.Constants

/**
 * Production [HTTPClient] for Android.
 *
 * Delegates to [HttpURLConnectionHTTPClient] and sends the SDK default headers
 * (`Content-Type`, `User-Agent`, `Origin`, `platform`). Headers set on the request
 * override these defaults. Request and response details are logged via [logger].
 */
internal class LiveHTTPClient(
    dataLoader: HTTPDataLoading = HttpURLConnectionDataLoader(),
    logger: Logger = Logger(),
) : HTTPClient {
    private val delegate = HttpURLConnectionHTTPClient(
        dataLoader = dataLoader,
        defaultHeaders = {
            mapOf(
                Constants.headerContentType to Constants.headerContentTypeValue,
                Constants.headerUserAgentKey to DeviceInformationProvider.userAgent,
                Constants.headerOriginKey to Constants.headerOriginValue,
                Constants.headerPlatformKey to Constants.headerPlatformValue,
            )
        },
        logRequest = { request, headers ->
            logger.logRequestDetails(request.url.toString(), request.method.value, headers, request.body)
        },
        logResponse = { request, response ->
            logger.logResponseDetails(
                request.url.toString(),
                response.statusCode,
                response.headers,
                response.body.toByteArray(),
            )
        },
    )

    override suspend fun request(request: HTTPRequest): String = delegate.request(request)
}
