//------------------------------------------------------------------------------
//  File:          AnalyticsEvent.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.models

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpoint

/**
 * Analytics events tracked by the SDK, with their wire names and API endpoints.
 */
internal enum class AnalyticsEvent(
    val value: String,
) {
    VIEW_PLACEMENT("view-placement"),
    CLICK_PLACEMENT("click-placement"),
    ;

    /**
     * The API endpoint that receives this event.
     */
    val endpoint: APIEndpoint
        get() =
            when (this) {
                VIEW_PLACEMENT -> APIEndpoint.ViewPlacement
                CLICK_PLACEMENT -> APIEndpoint.ClickPlacement
            }
}

