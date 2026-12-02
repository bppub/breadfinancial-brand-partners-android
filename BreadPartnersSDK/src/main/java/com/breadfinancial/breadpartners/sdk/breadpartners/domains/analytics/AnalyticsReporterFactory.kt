//------------------------------------------------------------------------------
//  File:          AnalyticsReporterFactory.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartners.domains.analytics

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.AnalyticsService
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.protocols.AnalyticsReporting
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpointProviding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient

/**
 * Creates [AnalyticsReporting] instances that send through the given [HTTPClient].
 */
internal interface AnalyticsReporterFactory {
    fun makeReporter(httpClient: HTTPClient): AnalyticsReporting
}

/**
 * Default [AnalyticsReporterFactory] that reuses a single [AnalyticsService] and creates [LiveAnalyticsReporter] instances.
 */
internal class LiveAnalyticsReporterFactory(
    endpointProvider: APIEndpointProviding,
) : AnalyticsReporterFactory {
    private val service = AnalyticsService(endpointProvider)

    override fun makeReporter(httpClient: HTTPClient): AnalyticsReporting =
        LiveAnalyticsReporter(service, httpClient)
}

