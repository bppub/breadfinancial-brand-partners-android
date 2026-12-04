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

    @Test
    fun emptyFirstEntriesDoNotFallBackToLaterEntries() {
        val response = PlacementsResponse(
            placements = listOf(
                PlacementsModel(),
                PlacementsModel(
                    id = "ignored",
                    renderContext = RenderContextModel(LOCATION = "ignored", SDK_TID = "ignored"),
                ),
            ),
            placementContent = listOf(
                PlacementContentModel(),
                PlacementContentModel(id = "ignored", contentType = "ignored"),
            ),
        )

        val payload = builder.build(
            name = "view-placement",
            placementResponse = response,
            timestamp = "",
            apiKey = "",
            userAgent = null,
        )

        val eventProperties = payload.props?.eventProperties
        assertNull(eventProperties?.placement?.id)
        assertNull(eventProperties?.placement?.placementContentId)
        assertNull(eventProperties?.placementContent?.id)
        assertEquals(mapOf("location" to null), eventProperties?.metadata)
        assertNull(payload.context?.trackingInfo?.userTrackingId)
        assertEquals("", payload.context?.timestamp)
        assertEquals("", payload.context?.apiKey)
    }

    @Test
    fun placementWithoutContentKeepsPlacementTrackingAndLocation() {
        val response = PlacementsResponse(
            placements = listOf(
                PlacementsModel(
                    id = "placement",
                    renderContext = RenderContextModel(LOCATION = "", SDK_TID = "tracking"),
                ),
            ),
        )

        val payload = builder.build(
            name = "click-placement",
            placementResponse = response,
            timestamp = "timestamp",
            apiKey = "key",
            userAgent = "",
        )

        val eventProperties = payload.props?.eventProperties
        assertEquals("placement", eventProperties?.placement?.id)
        assertNull(eventProperties?.placement?.placementContentId)
        assertNull(eventProperties?.placement?.overlayContentId)
        assertEquals(mapOf("location" to ""), eventProperties?.metadata)
        assertEquals("tracking", payload.context?.trackingInfo?.userTrackingId)
        assertEquals("", payload.context?.browserCtx?.userAgent)
    }

    @Test
    fun contentWithoutPlacementPreservesEmptyAndPartialMetadata() {
        val response = PlacementsResponse(
            placementContent = listOf(
                PlacementContentModel(
                    id = "",
                    contentType = "",
                    metadata = MetadataModel(placementId = "", messageId = " "),
                ),
            ),
        )

        val payload = builder.build(
            name = "",
            placementResponse = response,
            timestamp = "timestamp",
            apiKey = "key",
            userAgent = null,
        )

        val eventProperties = payload.props?.eventProperties
        assertNull(eventProperties?.placement?.id)
        assertEquals("", eventProperties?.placement?.placementContentId)
        assertEquals("", eventProperties?.placement?.overlayContentId)
        assertEquals("", eventProperties?.placementContent?.contentType)
        assertEquals("", eventProperties?.placementContent?.metadata?.placementId)
        assertEquals(" ", eventProperties?.placementContent?.metadata?.messageId)
        assertEquals("", payload.name)
        assertNull(payload.context?.trackingInfo?.userTrackingId)
    }

    @Test
    fun repeatedBuildsUseOnlySuppliedContextValues() {
        val response = PlacementsResponse()

        val first = builder.build("view-placement", response, "first", "one", "device-one")
        val second = builder.build("view-placement", response, "second", "two", "device-two")

        assertEquals("first", first.context?.timestamp)
        assertEquals("one", first.context?.apiKey)
        assertEquals("device-one", first.context?.browserCtx?.userAgent)
        assertEquals("second", second.context?.timestamp)
        assertEquals("two", second.context?.apiKey)
        assertEquals("device-two", second.context?.browserCtx?.userAgent)
        assertEquals(builder.build("view-placement", response, "first", "one", "device-one"), first)
    }
}
