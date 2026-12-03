//------------------------------------------------------------------------------
//  File:          AnalyticsPayloadBuilderTest.kt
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

import com.breadfinancial.breadpartners.sdk.networking.models.MetadataModel
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementContentModel
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsModel
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsResponse
import com.breadfinancial.breadpartners.sdk.networking.models.RenderContextModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AnalyticsPayloadBuilderTest {
    private val builder = AnalyticsPayloadBuilder()

    @Test
    fun selectsFirstPlacementAndFirstContentIndependentlyAndPreservesMetadata() {
        val response = PlacementsResponse(
            placements = listOf(
                PlacementsModel(
                    id = "placement-1",
                    renderContext = RenderContextModel(LOCATION = "home", SDK_TID = "tid-1"),
                ),
            ),
            placementContent = listOf(
                PlacementContentModel(
                    id = "content-1",
                    contentType = "html",
                    metadata = MetadataModel(placementId = "placement-1"),
                ),
            ),
        )

        val payload = builder.build(
            name = "view-placement",
            placementResponse = response,
            timestamp = "2026-12-02T10:00:00Z",
            apiKey = "key",
            userAgent = "agent",
        )

        assertEquals("view-placement", payload.name)
        val eventProperties = payload.props?.eventProperties
        assertEquals("placement-1", eventProperties?.placement?.id)
        assertEquals("content-1", eventProperties?.placement?.placementContentId)
        assertEquals("content-1", eventProperties?.placement?.overlayContentId)
        assertEquals("content-1", eventProperties?.placementContent?.id)
        assertEquals("html", eventProperties?.placementContent?.contentType)
        assertEquals("placement-1", eventProperties?.placementContent?.metadata?.placementId)
        assertEquals(mapOf("location" to "home"), eventProperties?.metadata)
        assertNull(eventProperties?.actionTarget)
        assertEquals(emptyMap<String, String>(), payload.props?.userProperties)

        val context = payload.context
        assertEquals("2026-12-02T10:00:00Z", context?.timestamp)
        assertEquals("key", context?.apiKey)
        assertEquals("bread-partners-sdk-android", context?.browserCtx?.library?.name)
        assertEquals("0.0.1", context?.browserCtx?.library?.version)
        assertEquals("agent", context?.browserCtx?.userAgent)
        assertEquals("ToDo", context?.browserCtx?.page?.path)
        assertNull(context?.browserCtx?.page?.url)
        assertEquals("tid-1", context?.trackingInfo?.userTrackingId)
        assertEquals("ToDO", context?.trackingInfo?.sessionTrackingId)
    }

    @Test
    fun absentResponseFieldsRetainEmptyObjectsNullLocationAndPlaceholders() {
        val payload = builder.build(
            name = "click-placement",
            placementResponse = PlacementsResponse(),
            timestamp = "ts",
            apiKey = "key",
            userAgent = null,
        )

        val eventProperties = payload.props?.eventProperties
        assertNull(eventProperties?.placement?.id)
        assertNull(eventProperties?.placement?.placementContentId)
        assertNull(eventProperties?.placementContent?.id)
        assertEquals(mapOf("location" to null), eventProperties?.metadata)
        assertNull(payload.context?.browserCtx?.userAgent)
        assertNull(payload.context?.trackingInfo?.userTrackingId)
    }
}
