//------------------------------------------------------------------------------
//  File:          LiveAnalyticsReporter.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.device.DeviceInformationProvider
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.AnalyticsService
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.models.AnalyticsEvent
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.protocols.AnalyticsReporting
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.utilities.TimestampUtils
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsResponse
import java.util.Date

/**
 * Reports analytics events using [AnalyticsService] and the device user agent.
 */
internal class LiveAnalyticsReporter(
    private val service: AnalyticsService,
    private val httpClient: HTTPClient,
) : AnalyticsReporting {
    override suspend fun send(
        event: AnalyticsEvent,
        placementResponse: PlacementsResponse,
    ) {
        val timestamp = TimestampUtils.formattedUTCTimestamp(Date())
        service.send(
            event = event,
            httpClient = httpClient,
            placementResponse = placementResponse,
            timestamp = timestamp,
            apiKey = "",
            userAgent = DeviceInformationProvider.userAgent,
        )
    }
}

