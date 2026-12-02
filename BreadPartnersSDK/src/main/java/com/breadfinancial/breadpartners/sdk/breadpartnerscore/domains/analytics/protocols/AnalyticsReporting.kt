//------------------------------------------------------------------------------
//  File:          AnalyticsReporting.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.protocols

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.models.AnalyticsEvent
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsResponse

/**
 * Reports analytics events for placements.
 */
internal interface AnalyticsReporting {
    /**
     * Sends the given [event] for the placements in [placementResponse].
     */
    suspend fun send(
        event: AnalyticsEvent,
        placementResponse: PlacementsResponse,
    )
}

