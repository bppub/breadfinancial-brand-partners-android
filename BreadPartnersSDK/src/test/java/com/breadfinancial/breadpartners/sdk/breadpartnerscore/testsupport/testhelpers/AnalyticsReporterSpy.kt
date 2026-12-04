//------------------------------------------------------------------------------
//  File:          AnalyticsReporterSpy.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.models.AnalyticsEvent
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.protocols.AnalyticsReporting
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsResponse

/**
 * Test double for [AnalyticsReporting] that records every call in order.
 */
internal class AnalyticsReporterSpy : AnalyticsReporting {
    data class Call(
        val event: AnalyticsEvent,
        val placementResponse: PlacementsResponse,
    )

    private val lock = Any()
    private val recorded = mutableListOf<Call>()

    val calls: List<Call>
        get() = synchronized(lock) { recorded.toList() }

    override suspend fun send(
        event: AnalyticsEvent,
        placementResponse: PlacementsResponse,
    ) {
        synchronized(lock) { recorded += Call(event, placementResponse) }
    }
}
