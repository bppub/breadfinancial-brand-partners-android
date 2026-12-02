//------------------------------------------------------------------------------
//  File:          AnalyticsService.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.models.AnalyticsEvent
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpointProviding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPMethod
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsResponse
import com.breadfinancial.breadpartners.sdk.utilities.Constants
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException

/**
 * Sends analytics events for placements.
 *
 * Errors are ignored, matching the iOS service. Cancellation is rethrown so
 * coroutine cancellation still propagates.
 */
internal class AnalyticsService(
    private val endpointProvider: APIEndpointProviding,
) {
    private val payloadBuilder = AnalyticsPayloadBuilder()

    suspend fun send(
        event: AnalyticsEvent,
        httpClient: HTTPClient,
        placementResponse: PlacementsResponse,
        timestamp: String,
        apiKey: String,
        userAgent: String?,
    ) {
        val payload = payloadBuilder.build(
            name = event.value,
            placementResponse = placementResponse,
            timestamp = timestamp,
            apiKey = apiKey,
            userAgent = userAgent,
        )

        try {
            httpClient.request(
                HTTPRequest(
                    url = endpointProvider.url(event.endpoint),
                    method = HTTPMethod.OPTIONS,
                    headers = mapOf(
                        Constants.headerAuthorityKey to Constants.headerAuthorityValue,
                        Constants.headerAcceptKey to Constants.headerAcceptValue,
                        Constants.headerAcceptEncodingKey to Constants.headerAcceptEncodingValue,
                        Constants.headerAcceptLanguageKey to Constants.headerAcceptLanguageValue,
                        Constants.headerAccessControlRequestHeadersKey to
                            Constants.headerAccessControlRequestHeadersValue,
                        Constants.headerAccessControlRequestMethodKey to Constants.headerAccessControlRequestMethodValue,
                    ),
                    body = Gson().toJson(payload).toByteArray(),
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Analytics is fire-and-forget; transport and encoding errors are ignored.
        }
    }
}
