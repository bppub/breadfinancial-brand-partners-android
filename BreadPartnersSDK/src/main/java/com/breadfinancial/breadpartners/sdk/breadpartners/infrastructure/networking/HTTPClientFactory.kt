//------------------------------------------------------------------------------
//  File:          HTTPClientFactory.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.logging.Logger
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPDataLoading
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HttpURLConnectionDataLoader

/**
 * Creates [HTTPClient] instances so callers do not depend on a concrete client.
 */
internal interface HTTPClientFactory {
    fun makeClient(logger: Logger): HTTPClient
}

/**
 * Default [HTTPClientFactory] that creates [LiveHTTPClient] instances.
 * The transport can be injected; it defaults to [HttpURLConnectionDataLoader].
 */
internal class LiveHTTPClientFactory(
    val dataLoader: HTTPDataLoading = HttpURLConnectionDataLoader(),
) : HTTPClientFactory {
    override fun makeClient(logger: Logger): HTTPClient = LiveHTTPClient(dataLoader, logger)
}
