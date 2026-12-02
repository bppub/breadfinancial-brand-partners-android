//------------------------------------------------------------------------------
//  File:          AnalyticsPayloadBuilder.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.models.AnalyticsModels
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsResponse

/**
 * Builds the analytics payload for placement events.
 */
internal class AnalyticsPayloadBuilder {
    /**
     * Creates the analytics payload for the first placement and placement content in [placementResponse].
     */
    fun build(
        name: String,
        placementResponse: PlacementsResponse,
        timestamp: String,
        apiKey: String,
        userAgent: String?,
    ): AnalyticsModels.Payload {
        val placement = placementResponse.placements?.firstOrNull()
        val content = placementResponse.placementContent?.firstOrNull()

        return AnalyticsModels.Payload(
            name = name,
            props = AnalyticsModels.Props(
                eventProperties = AnalyticsModels.EventProperties(
                    placement = AnalyticsModels.Placement(
                        id = placement?.id,
                        placementContentId = content?.id,
                        overlayContentId = content?.id,
                    ),
                    placementContent = AnalyticsModels.PlacementContent(
                        id = content?.id,
                        contentType = content?.contentType,
                        metadata = content?.metadata,
                    ),
                    metadata = mapOf("location" to placement?.renderContext?.LOCATION),
                    actionTarget = null,
                ),
                userProperties = emptyMap(),
            ),
            context = AnalyticsModels.Context(
                timestamp = timestamp,
                apiKey = apiKey,
                browserCtx = AnalyticsModels.BrowserCtx(
                    library = AnalyticsModels.Library(
                        name = "bread-partners-sdk-android",
                        version = "0.0.1",
                    ),
                    userAgent = userAgent,
                    page = AnalyticsModels.Page(
                        path = "ToDo",
                        url = null,
                    ),
                ),
                trackingInfo = AnalyticsModels.TrackingInfo(
                    userTrackingId = placement?.renderContext?.SDK_TID,
                    sessionTrackingId = "ToDO",
                ),
            ),
        )
    }
}

