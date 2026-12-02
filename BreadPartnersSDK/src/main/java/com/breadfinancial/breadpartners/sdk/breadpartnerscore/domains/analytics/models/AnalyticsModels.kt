//------------------------------------------------------------------------------
//  File:          AnalyticsModels.kt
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

import com.breadfinancial.breadpartners.sdk.networking.models.MetadataModel

/**
 * Platform-independent analytics payload models, mirroring the iOS `Analytics` namespace.
 */
internal object AnalyticsModels {
    data class PlacementContent(
        val id: String?,
        val contentType: String?,
        val metadata: MetadataModel?,
    )

    data class Placement(
        val id: String?,
        val placementContentId: String?,
        val overlayContentId: String?,
    )

    data class EventProperties(
        val placement: Placement?,
        val placementContent: PlacementContent?,
        val metadata: Map<String, String?>?,
        val actionTarget: String?,
    )

    data class Props(
        val eventProperties: EventProperties?,
        val userProperties: Map<String, String>?,
    )

    data class Library(
        val name: String?,
        val version: String?,
    )

    data class Page(
        val path: String?,
        val url: String?,
    )

    data class BrowserCtx(
        val library: Library?,
        val userAgent: String?,
        val page: Page?,
    )

    data class TrackingInfo(
        val userTrackingId: String?,
        val sessionTrackingId: String?,
    )

    data class Context(
        val timestamp: String?,
        val apiKey: String?,
        val browserCtx: BrowserCtx?,
        val trackingInfo: TrackingInfo?,
    )

    data class Payload(
        val name: String?,
        val props: Props?,
        val context: Context?,
    )
}

