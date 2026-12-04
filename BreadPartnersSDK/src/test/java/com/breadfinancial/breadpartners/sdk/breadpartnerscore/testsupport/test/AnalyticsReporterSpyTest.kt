//------------------------------------------------------------------------------
//  File:          AnalyticsReporterSpyTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.test

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.models.AnalyticsEvent
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.AnalyticsReporterSpy
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsResponse
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsReporterSpyTest {
    @Test
    fun startsWithoutRecordedCalls() {
        assertTrue(AnalyticsReporterSpy().calls.isEmpty())
    }

    @Test
    fun recordsEventAndResponseInOrder() {
        val reporter = AnalyticsReporterSpy()
        val textResponse = PlacementsResponse()
        val popupResponse = PlacementsResponse(placements = emptyList())

        runBlocking {
            reporter.send(AnalyticsEvent.VIEW_PLACEMENT, textResponse)
            reporter.send(AnalyticsEvent.CLICK_PLACEMENT, popupResponse)
        }

        val calls = reporter.calls
        assertEquals(listOf(AnalyticsEvent.VIEW_PLACEMENT, AnalyticsEvent.CLICK_PLACEMENT), calls.map { it.event })
        assertEquals(listOf(textResponse, popupResponse), calls.map { it.placementResponse })
    }
}
